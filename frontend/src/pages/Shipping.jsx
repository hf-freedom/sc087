import React, { useState, useEffect } from 'react'
import { Table, Button, Modal, Form, Input, Select, message, Tag, Space, Popconfirm, Tabs, DatePicker, InputNumber } from 'antd'
import { EyeOutlined, CheckOutlined, WarningOutlined } from '@ant-design/icons'
import axios from 'axios'
import dayjs from 'dayjs'

const { Option } = Select
const { TabPane } = Tabs

function Shipping() {
  const [shippingRecords, setShippingRecords] = useState([])
  const [loading, setLoading] = useState(false)
  const [detailModalVisible, setDetailModalVisible] = useState(false)
  const [currentRecord, setCurrentRecord] = useState(null)
  const [updateModalVisible, setUpdateModalVisible] = useState(false)
  const [lostModalVisible, setLostModalVisible] = useState(false)
  const [updateForm] = Form.useForm()
  const [lostForm] = Form.useForm()

  useEffect(() => {
    fetchShippingRecords()
  }, [])

  const fetchShippingRecords = async () => {
    setLoading(true)
    try {
      const response = await axios.get('/api/shipping')
      setShippingRecords(response.data)
    } catch (error) {
      message.error('获取邮寄列表失败')
      console.error(error)
    } finally {
      setLoading(false)
    }
  }

  const handleUpdate = async (values) => {
    try {
      const request = {
        ...values,
        estimatedDeliveryDate: values.estimatedDeliveryDate ? values.estimatedDeliveryDate.format('YYYY-MM-DD') : null,
      }
      await axios.post(`/api/shipping/${currentRecord.id}/update`, request)
      message.success('邮寄状态更新成功')
      setUpdateModalVisible(false)
      updateForm.resetFields()
      fetchShippingRecords()
    } catch (error) {
      message.error('更新失败')
      console.error(error)
    }
  }

  const handleReportLost = async (values) => {
    try {
      await axios.post(`/api/shipping/${currentRecord.id}/report-lost`, values)
      message.success('已报告邮寄丢失，赔付流程已启动')
      setLostModalVisible(false)
      lostForm.resetFields()
      fetchShippingRecords()
    } catch (error) {
      message.error('操作失败')
      console.error(error)
    }
  }

  const handleReceive = async (recordId) => {
    try {
      await axios.post(`/api/shipping/${recordId}/receive`)
      message.success('已确认签收')
      fetchShippingRecords()
    } catch (error) {
      message.error('操作失败')
      console.error(error)
    }
  }

  const getStatusColor = (status) => {
    const colorMap = {
      '待发货': 'orange',
      '已发货': 'blue',
      '运输中': 'cyan',
      '已签收': 'green',
      '已退回': 'gold',
      '已丢失': 'red',
    }
    return colorMap[status] || 'default'
  }

  const getTypeColor = (type) => {
    return type === '退回' ? 'orange' : 'blue'
  }

  const columns = [
    {
      title: '邮寄编号',
      dataIndex: 'shippingNo',
      key: 'shippingNo',
      width: 140,
    },
    {
      title: '关联订单',
      dataIndex: 'orderNo',
      key: 'orderNo',
      width: 140,
    },
    {
      title: '邮寄类型',
      dataIndex: 'shippingType',
      key: 'shippingType',
      render: (type) => (
        <Tag color={getTypeColor(type)}>{type}</Tag>
      ),
    },
    {
      title: '运单号',
      dataIndex: 'trackingNumber',
      key: 'trackingNumber',
      render: (track) => track || '-',
    },
    {
      title: '物流公司',
      dataIndex: 'shippingCompany',
      key: 'shippingCompany',
      render: (company) => company || '-',
    },
    {
      title: '收件人',
      dataIndex: 'receiverName',
      key: 'receiverName',
    },
    {
      title: '收件电话',
      dataIndex: 'receiverPhone',
      key: 'receiverPhone',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => (
        <Tag color={getStatusColor(status)}>
          {status === '已丢失' ? (
            <Space>
              <WarningOutlined />
              {status}
            </Space>
          ) : status}
        </Tag>
      ),
    },
    {
      title: '发货日期',
      dataIndex: 'shippingDate',
      key: 'shippingDate',
      render: (date) => date || '-',
    },
    {
      title: '预计送达',
      dataIndex: 'estimatedDeliveryDate',
      key: 'estimatedDeliveryDate',
      render: (date) => date || '-',
    },
    {
      title: '签收日期',
      dataIndex: 'receivedDate',
      key: 'receivedDate',
      render: (date) => date || '-',
    },
    {
      title: '操作',
      key: 'action',
      width: 200,
      render: (_, record) => (
        <Space size="small">
          <Button
            type="link"
            size="small"
            icon={<EyeOutlined />}
            onClick={() => {
              setCurrentRecord(record)
              setDetailModalVisible(true)
            }}
          >
            详情
          </Button>
          {record.status === '运输中' && (
            <Button
              type="primary"
              size="small"
              onClick={() => {
                setCurrentRecord(record)
                setUpdateModalVisible(true)
              }}
            >
              更新状态
            </Button>
          )}
          {record.status === '运输中' && (
            <Button
              type="primary"
              size="small"
              danger
              onClick={() => {
                setCurrentRecord(record)
                setLostModalVisible(true)
              }}
            >
              报告丢失
            </Button>
          )}
          {record.status === '运输中' && (
            <Popconfirm
              title="确认已签收？"
              onConfirm={() => handleReceive(record.id)}
              okText="是"
              cancelText="否"
            >
              <Button type="primary" size="small" icon={<CheckOutlined />}>
                签收
              </Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ]

  return (
    <div>
      <h2 style={{ marginBottom: 16 }}>邮寄管理</h2>

      <Tabs defaultActiveKey="all">
        <TabPane tab="全部邮寄" key="all">
          <Table
            columns={columns}
            dataSource={shippingRecords}
            rowKey="id"
            loading={loading}
            bordered
            scroll={{ x: 1600 }}
          />
        </TabPane>
      </Tabs>

      <Modal
        title="邮寄详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={[
          <Button key="close" onClick={() => setDetailModalVisible(false)}>
            关闭
          </Button>,
        ]}
        width={700}
      >
        {currentRecord && (
          <div>
            <h4>基本信息</h4>
            <p><strong>邮寄编号：</strong>{currentRecord.shippingNo}</p>
            <p><strong>关联订单：</strong>{currentRecord.orderNo}</p>
            <p><strong>邮寄类型：</strong>
              <Tag color={getTypeColor(currentRecord.shippingType)}>
                {currentRecord.shippingType}
              </Tag>
            </p>
            <p><strong>当前状态：</strong>
              <Tag color={getStatusColor(currentRecord.status)}>
                {currentRecord.status}
              </Tag>
            </p>
            <hr />
            <h4>邮寄信息</h4>
            <p><strong>运单号：</strong>{currentRecord.trackingNumber || '-'}</p>
            <p><strong>物流公司：</strong>{currentRecord.shippingCompany || '-'}</p>
            <p><strong>邮寄方式：</strong>{currentRecord.shippingMethod || '-'}</p>
            <p><strong>发货日期：</strong>{currentRecord.shippingDate || '-'}</p>
            <p><strong>预计送达日期：</strong>{currentRecord.estimatedDeliveryDate || '-'}</p>
            <p><strong>签收日期：</strong>{currentRecord.receivedDate || '-'}</p>
            <hr />
            <h4>收件人信息</h4>
            <p><strong>收件人：</strong>{currentRecord.receiverName}</p>
            <p><strong>收件电话：</strong>{currentRecord.receiverPhone}</p>
            <p><strong>收件地址：</strong>{currentRecord.receiverProvince} {currentRecord.receiverCity} {currentRecord.receiverDistrict} {currentRecord.receiverAddress}</p>
            <hr />
            <h4>物品信息</h4>
            <p><strong>物品名称：</strong>{currentRecord.itemName || '-'}</p>
            <p><strong>物品数量：</strong>{currentRecord.itemQuantity || 0}</p>
            <p><strong>物品重量：</strong>{currentRecord.itemWeight ? `${currentRecord.itemWeight} kg` : '-'}</p>
            <p><strong>申报价值：</strong>{currentRecord.declaredValue ? `¥${currentRecord.declaredValue}` : '-'}</p>
            <hr />
            <h4>费用信息</h4>
            <p><strong>运费：</strong>{currentRecord.shippingFee ? `¥${currentRecord.shippingFee}` : '-'}</p>
            <p><strong>保价费：</strong>{currentRecord.insuranceFee ? `¥${currentRecord.insuranceFee}` : '-'}</p>
            <p><strong>总费用：</strong>{currentRecord.totalFee ? `¥${currentRecord.totalFee}` : '-'}</p>
            {currentRecord.status === '已丢失' && (
              <>
                <hr />
                <h4>丢失赔付信息</h4>
                <p><strong>丢失报告日期：</strong>{currentRecord.lostReportedDate || '-'}</p>
                <p><strong>赔付状态：</strong>{currentRecord.compensationStatus || '-'}</p>
                <p><strong>赔付金额：</strong>{currentRecord.compensationAmount ? `¥${currentRecord.compensationAmount}` : '-'}</p>
              </>
            )}
          </div>
        )}
      </Modal>

      <Modal
        title="更新邮寄状态"
        open={updateModalVisible}
        onCancel={() => {
          setUpdateModalVisible(false)
          updateForm.resetFields()
        }}
        onOk={() => updateForm.submit()}
        width={500}
      >
        <Form form={updateForm} layout="vertical" onFinish={handleUpdate}>
          <Form.Item
            name="status"
            label="邮寄状态"
            rules={[{ required: true, message: '请选择邮寄状态' }]}
          >
            <Select placeholder="请选择邮寄状态">
              <Option value="运输中">运输中</Option>
              <Option value="已签收">已签收</Option>
              <Option value="已退回">已退回</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="estimatedDeliveryDate"
            label="预计送达日期"
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="shippingFee"
            label="运费(元)"
          >
            <InputNumber min={0} precision={2} style={{ width: '100%' }} placeholder="请输入运费" />
          </Form.Item>
          <Form.Item
            name="insuranceFee"
            label="保价费(元)"
          >
            <InputNumber min={0} precision={2} style={{ width: '100%' }} placeholder="请输入保价费" />
          </Form.Item>
          <Form.Item
            name="trackingUpdates"
            label="物流更新信息"
          >
            <Input.TextArea placeholder="请输入物流更新信息" rows={3} />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="报告邮寄丢失"
        open={lostModalVisible}
        onCancel={() => {
          setLostModalVisible(false)
          lostForm.resetFields()
        }}
        onOk={() => lostForm.submit()}
        width={500}
      >
        <Form form={lostForm} layout="vertical" onFinish={handleReportLost}>
          <Form.Item
            name="lostDescription"
            label="丢失描述"
            rules={[{ required: true, message: '请输入丢失描述' }]}
          >
            <Input.TextArea placeholder="请详细描述丢失情况" rows={3} />
          </Form.Item>
          <Form.Item
            name="compensationAmount"
            label="赔付金额(元)"
            rules={[{ required: true, message: '请输入赔付金额' }]}
          >
            <InputNumber min={0} precision={2} style={{ width: '100%' }} placeholder="请输入赔付金额" />
          </Form.Item>
          <Form.Item
            name="handler"
            label="处理人员"
          >
            <Input placeholder="请输入处理人员" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default Shipping
