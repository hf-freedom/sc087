import React, { useState, useEffect } from 'react'
import { Table, Button, Modal, Form, Input, message, Tag, InputNumber } from 'antd'
import { PlusOutlined } from '@ant-design/icons'
import axios from 'axios'

function Stations() {
  const [stations, setStations] = useState([])
  const [loading, setLoading] = useState(false)
  const [modalVisible, setModalVisible] = useState(false)
  const [form] = Form.useForm()

  useEffect(() => {
    fetchStations()
  }, [])

  const fetchStations = async () => {
    setLoading(true)
    try {
      const response = await axios.get('/api/stations')
      setStations(response.data)
    } catch (error) {
      message.error('获取维修站列表失败')
      console.error(error)
    } finally {
      setLoading(false)
    }
  }

  const handleSubmit = async (values) => {
    try {
      await axios.post('/api/stations', values)
      message.success('维修站添加成功')
      setModalVisible(false)
      form.resetFields()
      fetchStations()
    } catch (error) {
      message.error('添加维修站失败')
      console.error(error)
    }
  }

  const columns = [
    {
      title: '维修站名称',
      dataIndex: 'stationName',
      key: 'stationName',
    },
    {
      title: '维修站编码',
      dataIndex: 'stationCode',
      key: 'stationCode',
    },
    {
      title: '省份',
      dataIndex: 'province',
      key: 'province',
    },
    {
      title: '城市',
      dataIndex: 'city',
      key: 'city',
    },
    {
      title: '地址',
      dataIndex: 'address',
      key: 'address',
      ellipsis: true,
    },
    {
      title: '联系人',
      dataIndex: 'contactPerson',
      key: 'contactPerson',
    },
    {
      title: '联系电话',
      dataIndex: 'contactPhone',
      key: 'contactPhone',
    },
    {
      title: '每日最大接单量',
      dataIndex: 'maxDailyOrders',
      key: 'maxDailyOrders',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        let color = 'green'
        if (status === '暂停营业') color = 'orange'
        if (status === '关闭') color = 'red'
        return <Tag color={color}>{status}</Tag>
      },
    },
  ]

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16 }}>
        <h2 style={{ margin: 0 }}>维修站管理</h2>
        <Button
          type="primary"
          icon={<PlusOutlined />}
          onClick={() => setModalVisible(true)}
        >
          添加维修站
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={stations}
        rowKey="id"
        loading={loading}
        bordered
      />

      <Modal
        title="添加维修站"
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
            name="stationName"
            label="维修站名称"
            rules={[{ required: true, message: '请输入维修站名称' }]}
          >
            <Input placeholder="请输入维修站名称" />
          </Form.Item>
          <Form.Item
            name="stationCode"
            label="维修站编码"
            rules={[{ required: true, message: '请输入维修站编码' }]}
          >
            <Input placeholder="请输入维修站编码" />
          </Form.Item>
          <Form.Item
            name="province"
            label="省份"
            rules={[{ required: true, message: '请输入省份' }]}
          >
            <Input placeholder="请输入省份" />
          </Form.Item>
          <Form.Item
            name="city"
            label="城市"
            rules={[{ required: true, message: '请输入城市' }]}
          >
            <Input placeholder="请输入城市" />
          </Form.Item>
          <Form.Item
            name="district"
            label="区县"
          >
            <Input placeholder="请输入区县" />
          </Form.Item>
          <Form.Item
            name="address"
            label="详细地址"
            rules={[{ required: true, message: '请输入详细地址' }]}
          >
            <Input.TextArea placeholder="请输入详细地址" rows={2} />
          </Form.Item>
          <Form.Item
            name="contactPerson"
            label="联系人"
            rules={[{ required: true, message: '请输入联系人' }]}
          >
            <Input placeholder="请输入联系人" />
          </Form.Item>
          <Form.Item
            name="contactPhone"
            label="联系电话"
            rules={[{ required: true, message: '请输入联系电话' }]}
          >
            <Input placeholder="请输入联系电话" />
          </Form.Item>
          <Form.Item
            name="maxDailyOrders"
            label="每日最大接单量"
            initialValue={50}
          >
            <InputNumber min={1} style={{ width: '100%' }} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default Stations
