import React, { useState, useEffect } from 'react'
import { Table, Button, Modal, Form, Input, message, Tag, InputNumber, Card, Statistic, Tabs } from 'antd'
import { PlusOutlined, WarningOutlined } from '@ant-design/icons'
import axios from 'axios'

const { TabPane } = Tabs

function SpareParts() {
  const [spareParts, setSpareParts] = useState([])
  const [loading, setLoading] = useState(false)
  const [modalVisible, setModalVisible] = useState(false)
  const [purchaseSuggestions, setPurchaseSuggestions] = useState([])
  const [transferSuggestions, setTransferSuggestions] = useState([])
  const [form] = Form.useForm()

  useEffect(() => {
    fetchSpareParts()
    fetchSuggestions()
  }, [])

  const fetchSpareParts = async () => {
    setLoading(true)
    try {
      const response = await axios.get('/api/spare-parts')
      setSpareParts(response.data)
    } catch (error) {
      message.error('获取备件列表失败')
      console.error(error)
    } finally {
      setLoading(false)
    }
  }

  const fetchSuggestions = async () => {
    try {
      const [purchaseRes, transferRes] = await Promise.all([
        axios.get('/api/spare-parts/purchase-suggestions'),
        axios.get('/api/spare-parts/transfer-suggestions'),
      ])
      setPurchaseSuggestions(purchaseRes.data)
      setTransferSuggestions(transferRes.data)
    } catch (error) {
      console.error('获取建议失败', error)
    }
  }

  const handleSubmit = async (values) => {
    try {
      await axios.post('/api/spare-parts', values)
      message.success('备件添加成功')
      setModalVisible(false)
      form.resetFields()
      fetchSpareParts()
      fetchSuggestions()
    } catch (error) {
      message.error('添加备件失败')
      console.error(error)
    }
  }

  const columns = [
    {
      title: '备件编码',
      dataIndex: 'partCode',
      key: 'partCode',
    },
    {
      title: '备件名称',
      dataIndex: 'partName',
      key: 'partName',
    },
    {
      title: '备件型号',
      dataIndex: 'partModel',
      key: 'partModel',
    },
    {
      title: '类别',
      dataIndex: 'category',
      key: 'category',
    },
    {
      title: '库存数量',
      dataIndex: 'stockQuantity',
      key: 'stockQuantity',
      render: (stock, record) => {
        let color = 'green'
        if (stock <= record.minStock) color = 'red'
        return (
          <Tag color={color}>
            {stock} / {record.maxStock}
          </Tag>
        )
      },
    },
    {
      title: '安全库存',
      dataIndex: 'minStock',
      key: 'minStock',
    },
    {
      title: '单价',
      dataIndex: 'unitPrice',
      key: 'unitPrice',
      render: (price) => `¥${price || 0}`,
    },
    {
      title: '单位',
      dataIndex: 'unit',
      key: 'unit',
    },
    {
      title: '库位',
      dataIndex: 'location',
      key: 'location',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => (
        <Tag color={status === '正常' ? 'green' : 'orange'}>
          {status}
        </Tag>
      ),
    },
  ]

  const suggestionColumns = [
    {
      title: '备件编码',
      dataIndex: 'partCode',
      key: 'partCode',
    },
    {
      title: '备件名称',
      dataIndex: 'partName',
      key: 'partName',
    },
    {
      title: '当前库存',
      dataIndex: 'currentStock',
      key: 'currentStock',
      render: (stock) => (
        <Tag color="red">{stock}</Tag>
      ),
    },
  ]

  const purchaseColumns = [
    ...suggestionColumns,
    {
      title: '建议采购数量',
      dataIndex: 'suggestedQuantity',
      key: 'suggestedQuantity',
    },
    {
      title: '单价',
      dataIndex: 'unitPrice',
      key: 'unitPrice',
      render: (price) => `¥${price || 0}`,
    },
    {
      title: '预计总价',
      dataIndex: 'totalPrice',
      key: 'totalPrice',
      render: (price) => `¥${price || 0}`,
    },
  ]

  const transferColumns = [
    ...suggestionColumns,
    {
      title: '需要数量',
      dataIndex: 'requiredQuantity',
      key: 'requiredQuantity',
    },
  ]

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16 }}>
        <h2 style={{ margin: 0 }}>备件管理</h2>
        <Button
          type="primary"
          icon={<PlusOutlined />}
          onClick={() => setModalVisible(true)}
        >
          添加备件
        </Button>
      </div>

      <Tabs defaultActiveKey="1">
        <TabPane tab="备件列表" key="1">
          <Table
            columns={columns}
            dataSource={spareParts}
            rowKey="id"
            loading={loading}
            bordered
          />
        </TabPane>
        <TabPane tab="采购建议" key="2">
          {purchaseSuggestions.length > 0 ? (
            <Table
              columns={purchaseColumns}
              dataSource={purchaseSuggestions}
              rowKey="partId"
              bordered
            />
          ) : (
            <Card>
              <Statistic
                title="库存状态"
                value="所有备件库存充足"
                prefix={<WarningOutlined style={{ color: '#3f8600' }} />}
                valueStyle={{ color: '#3f8600' }}
              />
            </Card>
          )}
        </TabPane>
        <TabPane tab="调拨建议" key="3">
          {transferSuggestions.length > 0 ? (
            <Table
              columns={transferColumns}
              dataSource={transferSuggestions}
              rowKey="partId"
              bordered
            />
          ) : (
            <Card>
              <Statistic
                title="库存状态"
                value="所有备件库存充足"
                prefix={<WarningOutlined style={{ color: '#3f8600' }} />}
                valueStyle={{ color: '#3f8600' }}
              />
            </Card>
          )}
        </TabPane>
      </Tabs>

      <Modal
        title="添加备件"
        open={modalVisible}
        onCancel={() => {
          setModalVisible(false)
          form.resetFields()
        }}
        onOk={() => form.submit()}
        width={800}
      >
        <Form form={form} layout="vertical" onFinish={handleSubmit}>
          <Form.Item
            name="partCode"
            label="备件编码"
            rules={[{ required: true, message: '请输入备件编码' }]}
          >
            <Input placeholder="请输入备件编码" />
          </Form.Item>
          <Form.Item
            name="partName"
            label="备件名称"
            rules={[{ required: true, message: '请输入备件名称' }]}
          >
            <Input placeholder="请输入备件名称" />
          </Form.Item>
          <Form.Item
            name="partModel"
            label="备件型号"
            rules={[{ required: true, message: '请输入备件型号' }]}
          >
            <Input placeholder="请输入备件型号" />
          </Form.Item>
          <Form.Item
            name="category"
            label="类别"
          >
            <Input placeholder="请输入类别" />
          </Form.Item>
          <Form.Item
            name="stockQuantity"
            label="库存数量"
            initialValue={0}
          >
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="minStock"
            label="安全库存"
            initialValue={10}
          >
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="maxStock"
            label="最大库存"
            initialValue={100}
          >
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="unitPrice"
            label="单价"
          >
            <InputNumber min={0} precision={2} style={{ width: '100%' }} placeholder="请输入单价" />
          </Form.Item>
          <Form.Item
            name="unit"
            label="单位"
          >
            <Input placeholder="请输入单位，如：个、件、台" />
          </Form.Item>
          <Form.Item
            name="location"
            label="库位"
          >
            <Input placeholder="请输入库位" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default SpareParts
