import React, { useState, useEffect } from 'react'
import { Table, Button, Modal, Form, Input, Select, message, Tag, Space, Popconfirm, Tabs, InputNumber, DatePicker } from 'antd'
import { EyeOutlined, GiftOutlined } from '@ant-design/icons'
import axios from 'axios'
import dayjs from 'dayjs'

const { Option } = Select
const { TabPane } = Tabs

function Coupons() {
  const [coupons, setCoupons] = useState([])
  const [loading, setLoading] = useState(false)
  const [detailModalVisible, setDetailModalVisible] = useState(false)
  const [currentCoupon, setCurrentCoupon] = useState(null)
  const [createModalVisible, setCreateModalVisible] = useState(false)
  const [createForm] = Form.useForm()

  useEffect(() => {
    fetchCoupons()
  }, [])

  const fetchCoupons = async () => {
    setLoading(true)
    try {
      const response = await axios.get('/api/coupons')
      setCoupons(response.data)
    } catch (error) {
      message.error('获取补偿券列表失败')
      console.error(error)
    } finally {
      setLoading(false)
    }
  }

  const handleCreate = async (values) => {
    try {
      const request = {
        ...values,
        validFrom: values.validFrom ? values.validFrom.format('YYYY-MM-DD') : null,
        validTo: values.validTo ? values.validTo.format('YYYY-MM-DD') : null,
      }
      await axios.post('/api/coupons', request)
      message.success('补偿券发放成功')
      setCreateModalVisible(false)
      createForm.resetFields()
      fetchCoupons()
    } catch (error) {
      message.error('发放失败')
      console.error(error)
    }
  }

  const handleUse = async (couponId) => {
    try {
      await axios.post(`/api/coupons/${couponId}/use`)
      message.success('补偿券已使用')
      fetchCoupons()
    } catch (error) {
      message.error('操作失败')
      console.error(error)
    }
  }

  const handleRevoke = async (couponId) => {
    try {
      await axios.post(`/api/coupons/${couponId}/revoke`)
      message.success('补偿券已作废')
      fetchCoupons()
    } catch (error) {
      message.error('操作失败')
      console.error(error)
    }
  }

  const getStatusColor = (status) => {
    const colorMap = {
      '待发放': 'default',
      '已发放': 'blue',
      '已使用': 'green',
      '已过期': 'orange',
      '已作废': 'red',
    }
    return colorMap[status] || 'default'
  }

  const getTypeColor = (type) => {
    const colorMap = {
      '维修超时补偿': 'orange',
      '邮寄丢失赔付': 'red',
      '客户满意度补偿': 'blue',
      '其他补偿': 'default',
    }
    return colorMap[type] || 'default'
  }

  const columns = [
    {
      title: '优惠券编号',
      dataIndex: 'couponNo',
      key: 'couponNo',
      width: 150,
    },
    {
      title: '关联订单',
      dataIndex: 'orderNo',
      key: 'orderNo',
      width: 150,
      render: (order) => order || '-',
    },
    {
      title: '优惠券类型',
      dataIndex: 'couponType',
      key: 'couponType',
      render: (type) => (
        <Tag color={getTypeColor(type)}>{type}</Tag>
      ),
    },
    {
      title: '面值',
      dataIndex: 'couponValue',
      key: 'couponValue',
      render: (value) => (
        <span style={{ fontSize: 16, fontWeight: 'bold', color: '#f5222d' }}>
          ¥{value || 0}
        </span>
      ),
    },
    {
      title: '剩余价值',
      dataIndex: 'remainingValue',
      key: 'remainingValue',
      render: (value, record) => (
        <span style={{ color: value < record.couponValue ? '#faad14' : '#52c41a' }}>
          ¥{value || 0}
        </span>
      ),
    },
    {
      title: '发放对象',
      dataIndex: 'recipientName',
      key: 'recipientName',
      render: (name) => name || '-',
    },
    {
      title: '联系电话',
      dataIndex: 'recipientPhone',
      key: 'recipientPhone',
      render: (phone) => phone || '-',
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
      title: '有效期',
      key: 'validPeriod',
      render: (_, record) => (
        <span>
          {record.validFrom || '-'} 至 {record.validTo || '-'}
        </span>
      ),
    },
    {
      title: '发放时间',
      dataIndex: 'issuedAt',
      key: 'issuedAt',
      render: (time) => time || '-',
      width: 160,
    },
    {
      title: '操作',
      key: 'action',
      width: 180,
      render: (_, record) => (
        <Space size="small">
          <Button
            type="link"
            size="small"
            icon={<EyeOutlined />}
            onClick={() => {
              setCurrentCoupon(record)
              setDetailModalVisible(true)
            }}
          >
            详情
          </Button>
          {record.status === '已发放' && (
            <Popconfirm
              title="确认使用此补偿券？"
              onConfirm={() => handleUse(record.id)}
              okText="是"
              cancelText="否"
            >
              <Button type="primary" size="small">
                使用
              </Button>
            </Popconfirm>
          )}
          {record.status === '已发放' && (
            <Popconfirm
              title="确认作废此补偿券？"
              onConfirm={() => handleRevoke(record.id)}
              okText="是"
              cancelText="否"
            >
              <Button size="small" danger>
                作废
              </Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ]

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16 }}>
        <h2 style={{ margin: 0 }}>补偿券管理</h2>
        <Button
          type="primary"
          icon={<GiftOutlined />}
          onClick={() => setCreateModalVisible(true)}
        >
          发放补偿券
        </Button>
      </div>

      <Tabs defaultActiveKey="all">
        <TabPane tab="全部补偿券" key="all">
          <Table
            columns={columns}
            dataSource={coupons}
            rowKey="id"
            loading={loading}
            bordered
            scroll={{ x: 1600 }}
          />
        </TabPane>
      </Tabs>

      <Modal
        title="补偿券详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={[
          <Button key="close" onClick={() => setDetailModalVisible(false)}>
            关闭
          </Button>,
        ]}
        width={700}
      >
        {currentCoupon && (
          <div>
            <h4>基本信息</h4>
            <p><strong>优惠券编号：</strong>{currentCoupon.couponNo}</p>
            <p><strong>关联订单：</strong>{currentCoupon.orderNo || '-'}</p>
            <p><strong>优惠券类型：</strong>
              <Tag color={getTypeColor(currentCoupon.couponType)}>
                {currentCoupon.couponType}
              </Tag>
            </p>
            <p><strong>当前状态：</strong>
              <Tag color={getStatusColor(currentCoupon.status)}>
                {currentCoupon.status}
              </Tag>
            </p>
            <hr />
            <h4>面值信息</h4>
            <p><strong>优惠券面值：</strong>
              <span style={{ fontSize: 18, fontWeight: 'bold', color: '#f5222d' }}>
                ¥{currentCoupon.couponValue || 0}
              </span>
            </p>
            <p><strong>已使用金额：</strong>¥{(currentCoupon.couponValue || 0) - (currentCoupon.remainingValue || 0)}</p>
            <p><strong>剩余金额：</strong>
              <span style={{ color: '#52c41a' }}>¥{currentCoupon.remainingValue || 0}</span>
            </p>
            <hr />
            <h4>发放信息</h4>
            <p><strong>发放对象：</strong>{currentCoupon.recipientName || '-'}</p>
            <p><strong>联系电话：</strong>{currentCoupon.recipientPhone || '-'}</p>
            <p><strong>发放原因：</strong>{currentCoupon.issueReason || '-'}</p>
            <p><strong>发放人员：</strong>{currentCoupon.issuerName || '-'}</p>
            <p><strong>发放时间：</strong>{currentCoupon.issuedAt || '-'}</p>
            <hr />
            <h4>有效期</h4>
            <p><strong>开始日期：</strong>{currentCoupon.validFrom || '-'}</p>
            <p><strong>结束日期：</strong>{currentCoupon.validTo || '-'}</p>
            {currentCoupon.status === '已使用' && (
              <>
                <hr />
                <h4>使用信息</h4>
                <p><strong>使用时间：</strong>{currentCoupon.usedAt || '-'}</p>
                <p><strong>使用说明：</strong>{currentCoupon.useDescription || '-'}</p>
              </>
            )}
            {currentCoupon.status === '已作废' && (
              <>
                <hr />
                <h4>作废信息</h4>
                <p><strong>作废时间：</strong>{currentCoupon.revokedAt || '-'}</p>
                <p><strong>作废原因：</strong>{currentCoupon.revokeReason || '-'}</p>
              </>
            )}
            <p><strong>备注信息：</strong>{currentCoupon.remarks || '-'}</p>
          </div>
        )}
      </Modal>

      <Modal
        title="发放补偿券"
        open={createModalVisible}
        onCancel={() => {
          setCreateModalVisible(false)
          createForm.resetFields()
        }}
        onOk={() => createForm.submit()}
        width={600}
      >
        <Form form={createForm} layout="vertical" onFinish={handleCreate}>
          <Form.Item
            name="couponType"
            label="补偿券类型"
            rules={[{ required: true, message: '请选择补偿券类型' }]}
          >
            <Select placeholder="请选择补偿券类型">
              <Option value="维修超时补偿">维修超时补偿</Option>
              <Option value="邮寄丢失赔付">邮寄丢失赔付</Option>
              <Option value="客户满意度补偿">客户满意度补偿</Option>
              <Option value="其他补偿">其他补偿</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="couponValue"
            label="补偿券面值(元)"
            rules={[{ required: true, message: '请输入补偿券面值' }]}
          >
            <InputNumber min={0} precision={2} style={{ width: '100%' }} placeholder="请输入补偿券面值" />
          </Form.Item>
          <Form.Item
            name="recipientName"
            label="发放对象"
            rules={[{ required: true, message: '请输入发放对象' }]}
          >
            <Input placeholder="请输入发放对象姓名" />
          </Form.Item>
          <Form.Item
            name="recipientPhone"
            label="联系电话"
          >
            <Input placeholder="请输入联系电话" />
          </Form.Item>
          <Form.Item
            name="issueReason"
            label="发放原因"
            rules={[{ required: true, message: '请输入发放原因' }]}
          >
            <Input.TextArea placeholder="请输入发放原因" rows={3} />
          </Form.Item>
          <Form.Item
            name="validFrom"
            label="有效期开始日期"
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="validTo"
            label="有效期结束日期"
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="issuerName"
            label="发放人员"
          >
            <Input placeholder="请输入发放人员" />
          </Form.Item>
          <Form.Item
            name="remarks"
            label="备注信息"
          >
            <Input.TextArea placeholder="请输入备注信息" rows={2} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default Coupons
