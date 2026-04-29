import React, { useState, useEffect } from 'react'
import { Table, Button, Modal, Form, Input, Select, message, Tag, Space, Popconfirm, InputNumber, Tabs } from 'antd'
import { EyeOutlined, CheckOutlined, PlayCircleOutlined, CheckCircleOutlined } from '@ant-design/icons'
import axios from 'axios'

const { Option } = Select
const { TabPane } = Tabs

function Orders() {
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(false)
  const [detailModalVisible, setDetailModalVisible] = useState(false)
  const [currentOrder, setCurrentOrder] = useState(null)
  const [inspectionModalVisible, setInspectionModalVisible] = useState(false)
  const [inspectionForm] = Form.useForm()
  const [shippingModalVisible, setShippingModalVisible] = useState(false)
  const [shippingForm] = Form.useForm()

  useEffect(() => {
    fetchOrders()
  }, [])

  const fetchOrders = async () => {
    setLoading(true)
    try {
      const response = await axios.get('/api/orders')
      setOrders(response.data)
    } catch (error) {
      message.error('获取订单列表失败')
      console.error(error)
    } finally {
      setLoading(false)
    }
  }

  const handleAccept = async (orderId) => {
    try {
      await axios.post(`/api/orders/${orderId}/accept`)
      message.success('接单成功')
      fetchOrders()
    } catch (error) {
      message.error('接单失败')
      console.error(error)
    }
  }

  const handleStartRepair = async (orderId) => {
    try {
      await axios.post(`/api/orders/${orderId}/start-repair`)
      message.success('开始维修')
      fetchOrders()
    } catch (error) {
      message.error('操作失败')
      console.error(error)
    }
  }

  const handleCompleteRepair = async (orderId) => {
    try {
      await axios.post(`/api/orders/${orderId}/complete-repair`)
      message.success('维修完成')
      fetchOrders()
    } catch (error) {
      message.error('操作失败')
      console.error(error)
    }
  }

  const handleCompleteOrder = async (orderId) => {
    try {
      await axios.post(`/api/orders/${orderId}/complete`)
      message.success('订单完成')
      fetchOrders()
    } catch (error) {
      message.error('操作失败')
      console.error(error)
    }
  }

  const handleApprove = async (orderId, approved) => {
    try {
      await axios.post(`/api/orders/${orderId}/approve?approved=${approved}`)
      message.success(approved ? '已同意维修方案' : '已拒绝维修方案，设备将退回')
      fetchOrders()
    } catch (error) {
      message.error('操作失败')
      console.error(error)
    }
  }

  const handleSubmitInspection = async (values) => {
    try {
      await axios.post(`/api/orders/${currentOrder.id}/inspection`, values)
      message.success('检测结果提交成功')
      setInspectionModalVisible(false)
      inspectionForm.resetFields()
      fetchOrders()
    } catch (error) {
      message.error('提交失败')
      console.error(error)
    }
  }

  const handleShip = async (values) => {
    try {
      await axios.post(`/api/orders/${currentOrder.id}/ship`, values)
      message.success('发货成功')
      setShippingModalVisible(false)
      shippingForm.resetFields()
      fetchOrders()
    } catch (error) {
      message.error('发货失败')
      console.error(error)
    }
  }

  const getStatusColor = (status) => {
    const colorMap = {
      '待接单': 'orange',
      '检测中': 'blue',
      '待确认': 'gold',
      '待维修': 'cyan',
      '维修中': 'purple',
      '待邮寄': 'magenta',
      '邮寄中': 'geekblue',
      '退回中': 'volcano',
      '已完成': 'green',
      '拒保': 'red',
      '换新中': 'purple',
    }
    return colorMap[status] || 'default'
  }

  const columns = [
    {
      title: '订单编号',
      dataIndex: 'orderNo',
      key: 'orderNo',
      width: 150,
    },
    {
      title: '序列号',
      dataIndex: 'serialNumber',
      key: 'serialNumber',
      width: 130,
    },
    {
      title: '产品名称',
      dataIndex: 'productName',
      key: 'productName',
      ellipsis: true,
    },
    {
      title: '客户名称',
      dataIndex: 'customerName',
      key: 'customerName',
    },
    {
      title: '维修站',
      dataIndex: 'stationName',
      key: 'stationName',
      ellipsis: true,
    },
    {
      title: '故障描述',
      dataIndex: 'faultDescription',
      key: 'faultDescription',
      ellipsis: true,
    },
    {
      title: '保修状态',
      dataIndex: 'warrantyStatus',
      key: 'warrantyStatus',
      render: (status) => (
        <Tag color={status === '在保' ? 'green' : 'red'}>{status}</Tag>
      ),
    },
    {
      title: '维修类型',
      dataIndex: 'repairType',
      key: 'repairType',
      render: (type) => type || '-',
    },
    {
      title: '费用',
      dataIndex: 'totalCost',
      key: 'totalCost',
      render: (cost) => cost ? `¥${cost}` : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => (
        <Tag color={getStatusColor(status)}>{status}</Tag>
      ),
    },
    {
      title: '创建时间',
      dataIndex: 'createdAt',
      key: 'createdAt',
      width: 160,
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
              setCurrentOrder(record)
              setDetailModalVisible(true)
            }}
          >
            详情
          </Button>
          {record.status === '待接单' && (
            <Popconfirm
              title="确认接单？"
              onConfirm={() => handleAccept(record.id)}
              okText="是"
              cancelText="否"
            >
              <Button type="primary" size="small" icon={<CheckOutlined />}>
                接单
              </Button>
            </Popconfirm>
          )}
          {record.status === '检测中' && (
            <Button
              type="primary"
              size="small"
              onClick={() => {
                setCurrentOrder(record)
                setInspectionModalVisible(true)
              }}
            >
              检测
            </Button>
          )}
          {record.status === '待确认' && (
            <>
              <Popconfirm
                title="确认同意维修方案？"
                onConfirm={() => handleApprove(record.id, true)}
                okText="是"
                cancelText="否"
              >
                <Button type="primary" size="small">
                  同意
                </Button>
              </Popconfirm>
              <Popconfirm
                title="确认拒绝？设备将退回"
                onConfirm={() => handleApprove(record.id, false)}
                okText="是"
                cancelText="否"
              >
                <Button size="small" danger>
                  拒绝
                </Button>
              </Popconfirm>
            </>
          )}
          {record.status === '待维修' && (
            <Popconfirm
              title="确认开始维修？"
              onConfirm={() => handleStartRepair(record.id)}
              okText="是"
              cancelText="否"
            >
              <Button type="primary" size="small" icon={<PlayCircleOutlined />}>
                开始维修
              </Button>
            </Popconfirm>
          )}
          {record.status === '维修中' && (
            <Popconfirm
              title="确认维修完成？"
              onConfirm={() => handleCompleteRepair(record.id)}
              okText="是"
              cancelText="否"
            >
              <Button type="primary" size="small" icon={<CheckCircleOutlined />}>
                完成维修
              </Button>
            </Popconfirm>
          )}
          {record.status === '待邮寄' && (
            <Button
              type="primary"
              size="small"
              onClick={() => {
                setCurrentOrder(record)
                setShippingModalVisible(true)
              }}
            >
              发货
            </Button>
          )}
          {record.status === '邮寄中' && (
            <Popconfirm
              title="确认订单完成？"
              onConfirm={() => handleCompleteOrder(record.id)}
              okText="是"
              cancelText="否"
            >
              <Button type="primary" size="small">
                确认完成
              </Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ]

  return (
    <div>
      <h2 style={{ marginBottom: 16 }}>售后订单</h2>

      <Tabs defaultActiveKey="all">
        <TabPane tab="全部订单" key="all">
          <Table
            columns={columns}
            dataSource={orders}
            rowKey="id"
            loading={loading}
            bordered
            scroll={{ x: 1600 }}
          />
        </TabPane>
      </Tabs>

      <Modal
        title="订单详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={[
          <Button key="close" onClick={() => setDetailModalVisible(false)}>
            关闭
          </Button>,
        ]}
        width={800}
      >
        {currentOrder && (
          <div>
            <h4>基本信息</h4>
            <p><strong>订单编号：</strong>{currentOrder.orderNo}</p>
            <p><strong>序列号：</strong>{currentOrder.serialNumber}</p>
            <p><strong>产品名称：</strong>{currentOrder.productName}</p>
            <p><strong>产品型号：</strong>{currentOrder.productModel}</p>
            <p><strong>客户名称：</strong>{currentOrder.customerName}</p>
            <p><strong>联系电话：</strong>{currentOrder.customerPhone}</p>
            <p><strong>地址：</strong>{currentOrder.province} {currentOrder.city} {currentOrder.district} {currentOrder.address}</p>
            <p><strong>维修站：</strong>{currentOrder.stationName}</p>
            <hr />
            <h4>故障信息</h4>
            <p><strong>故障描述：</strong>{currentOrder.faultDescription}</p>
            <p><strong>故障类别：</strong>{currentOrder.faultCategory || '-'}</p>
            <p><strong>保修状态：</strong>
              <Tag color={currentOrder.inWarranty ? 'green' : 'red'}>
                {currentOrder.warrantyStatus}
              </Tag>
            </p>
            <hr />
            <h4>处理信息</h4>
            <p><strong>检测结果：</strong>{currentOrder.inspectionResult || '-'}</p>
            <p><strong>检测结论：</strong>{currentOrder.inspectionConclusion || '-'}</p>
            <p><strong>维修类型：</strong>{currentOrder.repairType || '-'}</p>
            <p><strong>总费用：</strong>{currentOrder.totalCost ? `¥${currentOrder.totalCost}` : '-'}</p>
            <p><strong>当前状态：</strong>
              <Tag color={getStatusColor(currentOrder.status)}>
                {currentOrder.status}
              </Tag>
            </p>
            <p><strong>运单号：</strong>{currentOrder.trackingNumber || '-'}</p>
          </div>
        )}
      </Modal>

      <Modal
        title="提交检测结果"
        open={inspectionModalVisible}
        onCancel={() => {
          setInspectionModalVisible(false)
          inspectionForm.resetFields()
        }}
        onOk={() => inspectionForm.submit()}
        width={700}
      >
        <Form form={inspectionForm} layout="vertical" onFinish={handleSubmitInspection}>
          <Form.Item
            name="appearanceCheck"
            label="外观检查"
          >
            <Input.TextArea placeholder="请输入外观检查结果" rows={2} />
          </Form.Item>
          <Form.Item
            name="functionalityCheck"
            label="功能检查"
          >
            <Input.TextArea placeholder="请输入功能检查结果" rows={2} />
          </Form.Item>
          <Form.Item
            name="faultDiagnosis"
            label="故障诊断"
            rules={[{ required: true, message: '请输入故障诊断' }]}
          >
            <Input.TextArea placeholder="请输入故障诊断结果" rows={3} />
          </Form.Item>
          <Form.Item
            name="rootCause"
            label="根本原因"
          >
            <Input.TextArea placeholder="请输入根本原因分析" rows={2} />
          </Form.Item>
          <Form.Item
            name="recommendedAction"
            label="建议处理方案"
          >
            <Input.TextArea placeholder="请输入建议处理方案" rows={2} />
          </Form.Item>
          <Form.Item
            name="conclusion"
            label="检测结论"
            rules={[{ required: true, message: '请选择检测结论' }]}
          >
            <Select placeholder="请选择检测结论">
              <Option value="免费维修">免费维修</Option>
              <Option value="付费维修">付费维修</Option>
              <Option value="换新">换新</Option>
              <Option value="拒保">拒保</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="repairCost"
            label="维修费用(元)"
          >
            <InputNumber min={0} precision={2} style={{ width: '100%' }} placeholder="请输入维修费用" />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="发货信息"
        open={shippingModalVisible}
        onCancel={() => {
          setShippingModalVisible(false)
          shippingForm.resetFields()
        }}
        onOk={() => shippingForm.submit()}
        width={500}
      >
        <Form form={shippingForm} layout="vertical" onFinish={handleShip}>
          <Form.Item
            name="shippingMethod"
            label="邮寄方式"
            rules={[{ required: true, message: '请选择邮寄方式' }]}
          >
            <Select placeholder="请选择邮寄方式">
              <Option value="顺丰快递">顺丰快递</Option>
              <Option value="京东物流">京东物流</Option>
              <Option value="EMS">EMS</Option>
              <Option value="其他">其他</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="shippingCompany"
            label="物流公司"
            rules={[{ required: true, message: '请输入物流公司' }]}
          >
            <Input placeholder="请输入物流公司" />
          </Form.Item>
          <Form.Item
            name="trackingNumber"
            label="运单号"
            rules={[{ required: true, message: '请输入运单号' }]}
          >
            <Input placeholder="请输入运单号" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default Orders
