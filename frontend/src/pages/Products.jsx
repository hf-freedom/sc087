import React, { useState, useEffect } from 'react'
import { Table, Button, Modal, Form, Input, DatePicker, Select, message, Tag } from 'antd'
import { PlusOutlined, SearchOutlined } from '@ant-design/icons'
import axios from 'axios'
import dayjs from 'dayjs'

const { Option } = Select

function Products() {
  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(false)
  const [modalVisible, setModalVisible] = useState(false)
  const [checkModalVisible, setCheckModalVisible] = useState(false)
  const [warrantyResult, setWarrantyResult] = useState(null)
  const [form] = Form.useForm()
  const [checkForm] = Form.useForm()

  useEffect(() => {
    fetchProducts()
  }, [])

  const fetchProducts = async () => {
    setLoading(true)
    try {
      const response = await axios.get('/api/products')
      setProducts(response.data)
    } catch (error) {
      message.error('获取产品列表失败')
      console.error(error)
    } finally {
      setLoading(false)
    }
  }

  const handleSubmit = async (values) => {
    try {
      const data = {
        ...values,
        purchaseDate: values.purchaseDate ? values.purchaseDate.format('YYYY-MM-DD') : null,
        warrantyStartDate: values.warrantyStartDate ? values.warrantyStartDate.format('YYYY-MM-DD') : null,
        warrantyEndDate: values.warrantyEndDate ? values.warrantyEndDate.format('YYYY-MM-DD') : null,
      }
      await axios.post('/api/products', data)
      message.success('产品添加成功')
      setModalVisible(false)
      form.resetFields()
      fetchProducts()
    } catch (error) {
      message.error('添加产品失败')
      console.error(error)
    }
  }

  const handleCheckWarranty = async (values) => {
    try {
      const response = await axios.get(`/api/products/check-warranty?serialNumber=${values.serialNumber}`)
      setWarrantyResult(response.data)
    } catch (error) {
      message.error('查询保修状态失败')
      console.error(error)
    }
  }

  const columns = [
    {
      title: '产品名称',
      dataIndex: 'productName',
      key: 'productName',
    },
    {
      title: '产品型号',
      dataIndex: 'productModel',
      key: 'productModel',
    },
    {
      title: '序列号',
      dataIndex: 'serialNumber',
      key: 'serialNumber',
    },
    {
      title: '购买日期',
      dataIndex: 'purchaseDate',
      key: 'purchaseDate',
      render: (text) => text || '-',
    },
    {
      title: '保修开始日期',
      dataIndex: 'warrantyStartDate',
      key: 'warrantyStartDate',
      render: (text) => text || '-',
    },
    {
      title: '保修结束日期',
      dataIndex: 'warrantyEndDate',
      key: 'warrantyEndDate',
      render: (text) => text || '-',
    },
    {
      title: '保修政策',
      dataIndex: 'warrantyPolicy',
      key: 'warrantyPolicy',
      render: (text) => text || '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        let color = 'green'
        if (status === '已发放') color = 'blue'
        if (status === '报废') color = 'red'
        if (status === '返厂') color = 'orange'
        return <Tag color={color}>{status}</Tag>
      },
    },
  ]

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16 }}>
        <h2 style={{ margin: 0 }}>产品管理</h2>
        <div>
          <Button
            type="default"
            icon={<SearchOutlined />}
            onClick={() => setCheckModalVisible(true)}
            style={{ marginRight: 8 }}
          >
            检查保修
          </Button>
          <Button
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => setModalVisible(true)}
          >
            添加产品
          </Button>
        </div>
      </div>

      <Table
        columns={columns}
        dataSource={products}
        rowKey="id"
        loading={loading}
        bordered
      />

      <Modal
        title="添加产品"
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
            name="productName"
            label="产品名称"
            rules={[{ required: true, message: '请输入产品名称' }]}
          >
            <Input placeholder="请输入产品名称" />
          </Form.Item>
          <Form.Item
            name="productModel"
            label="产品型号"
            rules={[{ required: true, message: '请输入产品型号' }]}
          >
            <Input placeholder="请输入产品型号" />
          </Form.Item>
          <Form.Item
            name="serialNumber"
            label="序列号"
            rules={[{ required: true, message: '请输入序列号' }]}
          >
            <Input placeholder="请输入序列号" />
          </Form.Item>
          <Form.Item
            name="purchaseDate"
            label="购买日期"
            rules={[{ required: true, message: '请选择购买日期' }]}
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="warrantyStartDate"
            label="保修开始日期"
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="warrantyEndDate"
            label="保修结束日期"
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="warrantyMonths"
            label="保修期限(月)"
          >
            <Input type="number" placeholder="请输入保修期限" />
          </Form.Item>
          <Form.Item
            name="warrantyPolicy"
            label="保修政策"
          >
            <Select placeholder="请选择保修政策">
              <Option value="标准保修 - 1年">标准保修 - 1年</Option>
              <Option value="高级保修 - 2年">高级保修 - 2年</Option>
              <Option value="延保服务 - 3年">延保服务 - 3年</Option>
            </Select>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="检查保修状态"
        open={checkModalVisible}
        onCancel={() => {
          setCheckModalVisible(false)
          setWarrantyResult(null)
          checkForm.resetFields()
        }}
        footer={null}
      >
        <Form form={checkForm} layout="vertical" onFinish={handleCheckWarranty}>
          <Form.Item
            name="serialNumber"
            label="输入序列号"
            rules={[{ required: true, message: '请输入序列号' }]}
          >
            <Input placeholder="请输入序列号" />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" icon={<SearchOutlined />}>
              查询
            </Button>
          </Form.Item>
        </Form>

        {warrantyResult && (
          <div style={{ marginTop: 16, padding: 16, backgroundColor: '#f5f5f5', borderRadius: 8 }}>
            <p><strong>序列号：</strong>{warrantyResult.serialNumber}</p>
            <p><strong>保修状态：</strong>
              <Tag color={warrantyResult.inWarranty ? 'green' : 'red'}>
                {warrantyResult.status}
              </Tag>
            </p>
            <p><strong>是否在保：</strong>{warrantyResult.inWarranty ? '是' : '否'}</p>
          </div>
        )}
      </Modal>
    </div>
  )
}

export default Products
