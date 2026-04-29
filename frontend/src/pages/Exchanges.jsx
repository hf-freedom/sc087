import React, { useState, useEffect } from 'react'
import { Table, Button, Modal, Form, Input, Select, message, Tag, Space, Popconfirm, Tabs } from 'antd'
import { EyeOutlined, CheckOutlined } from '@ant-design/icons'
import axios from 'axios'

const { Option } = Select
const { TabPane } = Tabs

function Exchanges() {
  const [exchanges, setExchanges] = useState([])
  const [loading, setLoading] = useState(false)
  const [detailModalVisible, setDetailModalVisible] = useState(false)
  const [currentExchange, setCurrentExchange] = useState(null)
  const [processModalVisible, setProcessModalVisible] = useState(false)
  const [processForm] = Form.useForm()

  useEffect(() => {
    fetchExchanges()
  }, [])

  const fetchExchanges = async () => {
    setLoading(true)
    try {
      const response = await axios.get('/api/exchanges')
      setExchanges(response.data)
    } catch (error) {
      message.error('获取换新列表失败')
      console.error(error)
    } finally {
      setLoading(false)
    }
  }

  const handleProcess = async (values) => {
    try {
      await axios.post(`/api/exchanges/${currentExchange.id}/process`, values)
      message.success('处理成功')
      setProcessModalVisible(false)
      processForm.resetFields()
      fetchExchanges()
    } catch (error) {
      message.error('处理失败')
      console.error(error)
    }
  }

  const handleComplete = async (exchangeId) => {
    try {
      await axios.post(`/api/exchanges/${exchangeId}/complete`)
      message.success('换新完成')
      fetchExchanges()
    } catch (error) {
      message.error('操作失败')
      console.error(error)
    }
  }

  const getStatusColor = (status) => {
    const colorMap = {
      '待处理': 'orange',
      '处理中': 'blue',
      '已完成': 'green',
      '已取消': 'red',
    }
    return colorMap[status] || 'default'
  }

  const getOldDeviceStatusColor = (status) => {
    const colorMap = {
      '待处理': 'orange',
      '已报废': 'red',
      '已返厂': 'blue',
    }
    return colorMap[status] || 'default'
  }

  const columns = [
    {
      title: '换新编号',
      dataIndex: 'exchangeNo',
      key: 'exchangeNo',
      width: 150,
    },
    {
      title: '关联订单',
      dataIndex: 'orderNo',
      key: 'orderNo',
      width: 150,
    },
    {
      title: '旧产品序列号',
      dataIndex: 'oldSerialNumber',
      key: 'oldSerialNumber',
    },
    {
      title: '旧产品状态',
      dataIndex: 'oldDeviceStatus',
      key: 'oldDeviceStatus',
      render: (status) => (
        <Tag color={getOldDeviceStatusColor(status)}>{status}</Tag>
      ),
    },
    {
      title: '新产品序列号',
      dataIndex: 'newSerialNumber',
      key: 'newSerialNumber',
      render: (sn) => sn || '-',
    },
    {
      title: '换新类型',
      dataIndex: 'exchangeType',
      key: 'exchangeType',
    },
    {
      title: '换新原因',
      dataIndex: 'exchangeReason',
      key: 'exchangeReason',
      ellipsis: true,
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
      title: '完成时间',
      dataIndex: 'completedAt',
      key: 'completedAt',
      width: 160,
      render: (time) => time || '-',
    },
    {
      title: '操作',
      key: 'action',
      width: 150,
      render: (_, record) => (
        <Space size="small">
          <Button
            type="link"
            size="small"
            icon={<EyeOutlined />}
            onClick={() => {
              setCurrentExchange(record)
              setDetailModalVisible(true)
            }}
          >
            详情
          </Button>
          {record.status === '待处理' && (
            <Button
              type="primary"
              size="small"
              onClick={() => {
                setCurrentExchange(record)
                setProcessModalVisible(true)
              }}
            >
              处理
            </Button>
          )}
          {record.status === '处理中' && (
            <Popconfirm
              title="确认换新完成？"
              onConfirm={() => handleComplete(record.id)}
              okText="是"
              cancelText="否"
            >
              <Button type="primary" size="small" icon={<CheckOutlined />}>
                完成
              </Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ]

  return (
    <div>
      <h2 style={{ marginBottom: 16 }}>换新管理</h2>

      <Tabs defaultActiveKey="all">
        <TabPane tab="全部换新" key="all">
          <Table
            columns={columns}
            dataSource={exchanges}
            rowKey="id"
            loading={loading}
            bordered
            scroll={{ x: 1400 }}
          />
        </TabPane>
      </Tabs>

      <Modal
        title="换新详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={[
          <Button key="close" onClick={() => setDetailModalVisible(false)}>
            关闭
          </Button>,
        ]}
        width={700}
      >
        {currentExchange && (
          <div>
            <h4>基本信息</h4>
            <p><strong>换新编号：</strong>{currentExchange.exchangeNo}</p>
            <p><strong>关联订单：</strong>{currentExchange.orderNo}</p>
            <p><strong>换新类型：</strong>{currentExchange.exchangeType}</p>
            <p><strong>换新原因：</strong>{currentExchange.exchangeReason}</p>
            <p><strong>当前状态：</strong>
              <Tag color={getStatusColor(currentExchange.status)}>
                {currentExchange.status}
              </Tag>
            </p>
            <hr />
            <h4>旧产品信息</h4>
            <p><strong>序列号：</strong>{currentExchange.oldSerialNumber}</p>
            <p><strong>产品名称：</strong>{currentExchange.oldProductName}</p>
            <p><strong>产品型号：</strong>{currentExchange.oldProductModel}</p>
            <p><strong>设备状态：</strong>
              <Tag color={getOldDeviceStatusColor(currentExchange.oldDeviceStatus)}>
                {currentExchange.oldDeviceStatus}
              </Tag>
            </p>
            <hr />
            <h4>新产品信息</h4>
            <p><strong>序列号：</strong>{currentExchange.newSerialNumber || '-'}</p>
            <p><strong>产品名称：</strong>{currentExchange.newProductName || '-'}</p>
            <p><strong>产品型号：</strong>{currentExchange.newProductModel || '-'}</p>
            <hr />
            <h4>处理信息</h4>
            <p><strong>处理人员：</strong>{currentExchange.handler || '-'}</p>
            <p><strong>处理备注：</strong>{currentExchange.remarks || '-'}</p>
            <p><strong>创建时间：</strong>{currentExchange.createdAt}</p>
            <p><strong>完成时间：</strong>{currentExchange.completedAt || '-'}</p>
          </div>
        )}
      </Modal>

      <Modal
        title="处理换新"
        open={processModalVisible}
        onCancel={() => {
          setProcessModalVisible(false)
          processForm.resetFields()
        }}
        onOk={() => processForm.submit()}
        width={600}
      >
        <Form form={processForm} layout="vertical" onFinish={handleProcess}>
          <Form.Item
            name="oldDeviceStatus"
            label="旧设备处理方式"
            rules={[{ required: true, message: '请选择旧设备处理方式' }]}
          >
            <Select placeholder="请选择旧设备处理方式">
              <Option value="报废">报废</Option>
              <Option value="返厂">返厂</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="newSerialNumber"
            label="新产品序列号"
            rules={[{ required: true, message: '请输入新产品序列号' }]}
          >
            <Input placeholder="请输入新产品序列号" />
          </Form.Item>
          <Form.Item
            name="handler"
            label="处理人员"
          >
            <Input placeholder="请输入处理人员" />
          </Form.Item>
          <Form.Item
            name="remarks"
            label="处理备注"
          >
            <Input.TextArea placeholder="请输入处理备注" rows={3} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default Exchanges
