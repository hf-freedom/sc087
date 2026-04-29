import React, { useState } from 'react'
import { Form, Input, Select, Button, message, Card, Steps, Tag, Divider, Space } from 'antd'
import { CheckCircleOutlined } from '@ant-design/icons'
import axios from 'axios'

const { Option } = Select
const { Step } = Steps

function OrderSubmit() {
  const [form] = Form.useForm()
  const [currentStep, setCurrentStep] = useState(0)
  const [warrantyCheckResult, setWarrantyCheckResult] = useState(null)
  const [stationAssignment, setStationAssignment] = useState(null)
  const [submitResult, setSubmitResult] = useState(null)

  const checkWarranty = async () => {
    const serialNumber = form.getFieldValue('serialNumber')
    if (!serialNumber) {
      message.warning('请先输入序列号')
      return
    }
    try {
      const response = await axios.get(`/api/products/check-warranty?serialNumber=${serialNumber}`)
      setWarrantyCheckResult(response.data)
      if (response.data.valid) {
        message.success('保修校验通过')
      } else {
        message.warning(response.data.message || '产品不在保修期内')
      }
    } catch (error) {
      message.error('保修校验失败')
      console.error(error)
    }
  }

  const assignStation = async () => {
    const province = form.getFieldValue('province')
    const city = form.getFieldValue('city')
    if (!province || !city) {
      message.warning('请输入省份和城市')
      return
    }
    try {
      const district = form.getFieldValue('district') || ''
      const response = await axios.get(`/api/stations/assign?province=${province}&city=${city}&district=${district}`)
      setStationAssignment(response.data)
      message.success(`已分配维修站：${response.data.stationName}`)
    } catch (error) {
      message.error('分配维修站失败')
      console.error(error)
    }
  }

  const handleSubmit = async (values) => {
    try {
      const serialNumber = form.getFieldValue('serialNumber')
      const province = form.getFieldValue('province')
      const city = form.getFieldValue('city')
      const district = form.getFieldValue('district')
      const address = form.getFieldValue('address')
      const customerName = form.getFieldValue('customerName')
      const customerPhone = form.getFieldValue('customerPhone')
      const faultDescription = form.getFieldValue('faultDescription')
      const faultCategory = form.getFieldValue('faultCategory')
      const faultSeverity = form.getFieldValue('faultSeverity')
      const remarks = form.getFieldValue('remarks')

      const request = {
        serialNumber: serialNumber,
        province: province,
        city: city,
        district: district || '',
        address: address,
        customerName: customerName,
        customerPhone: customerPhone,
        stationId: stationAssignment?.id,
        faultDescription: faultDescription,
        faultCategory: faultCategory,
        faultSeverity: faultSeverity,
        note: remarks,
      }

      console.log('提交订单数据:', request)
      const response = await axios.post('/api/orders/submit', request)
      setSubmitResult(response.data)
      setCurrentStep(3)
      message.success('售后申请提交成功！')
    } catch (error) {
      message.error('提交失败：' + (error.response?.data || error.message))
      console.error(error)
    }
  }

  const nextStep = () => {
    if (currentStep === 0) {
      if (!warrantyCheckResult) {
        message.warning('请先进行保修校验')
        return
      }
      if (!warrantyCheckResult.valid) {
        message.warning('产品不在保修期内，无法继续')
        return
      }
    } else if (currentStep === 1) {
      if (!stationAssignment) {
        message.warning('请先分配维修站')
        return
      }
    }
    setCurrentStep(currentStep + 1)
  }

  const prevStep = () => {
    if (currentStep > 0) {
      setCurrentStep(currentStep - 1)
    }
  }

  const resetForm = () => {
    form.resetFields()
    setCurrentStep(0)
    setWarrantyCheckResult(null)
    setStationAssignment(null)
    setSubmitResult(null)
  }

  const steps = [
    { title: '基本信息' },
    { title: '地址与维修站' },
    { title: '故障信息' },
    { title: '完成' },
  ]

  return (
    <div>
      <h2 style={{ marginBottom: 24 }}>提交售后申请</h2>

      <Steps current={currentStep} style={{ marginBottom: 32 }}>
        {steps.map((item) => (
          <Step key={item.title} title={item.title} />
        ))}
      </Steps>

      {currentStep < 3 ? (
        <Card>
          <Form
            form={form}
            layout="vertical"
            onFinish={handleSubmit}
          >
            {currentStep === 0 && (
              <div>
                <Form.Item
                  name="serialNumber"
                  label="产品序列号"
                  rules={[{ required: true, message: '请输入产品序列号' }]}
                >
                  <Input placeholder="请输入产品序列号" />
                </Form.Item>

                {warrantyCheckResult && (
                  <Card
                    size="small"
                    style={{ marginBottom: 16, backgroundColor: warrantyCheckResult.valid ? '#f6ffed' : '#fff2f0' }}
                  >
                    <Space>
                      <CheckCircleOutlined style={{ color: warrantyCheckResult.valid ? '#52c41a' : '#ff4d4f', fontSize: 18 }} />
                      <span>
                        <strong>保修状态：</strong>
                        <Tag color={warrantyCheckResult.valid ? 'green' : 'red'}>
                          {warrantyCheckResult.inWarranty ? '在保' : '过保'}
                        </Tag>
                      </span>
                    </Space>
                    {warrantyCheckResult.product && (
                      <div style={{ marginTop: 12 }}>
                        <p><strong>产品名称：</strong>{warrantyCheckResult.product.productName}</p>
                        <p><strong>产品型号：</strong>{warrantyCheckResult.product.productModel}</p>
                        <p><strong>购买日期：</strong>{warrantyCheckResult.product.purchaseDate}</p>
                        <p><strong>保修截止日期：</strong>{warrantyCheckResult.product.warrantyEndDate}</p>
                        <p><strong>保修政策：</strong>{warrantyCheckResult.product.warrantyPolicy}</p>
                      </div>
                    )}
                  </Card>
                )}

                <Form.Item
                  name="customerName"
                  label="客户姓名"
                  rules={[{ required: true, message: '请输入客户姓名' }]}
                >
                  <Input placeholder="请输入客户姓名" />
                </Form.Item>

                <Form.Item
                  name="customerPhone"
                  label="联系电话"
                  rules={[{ required: true, message: '请输入联系电话' }]}
                >
                  <Input placeholder="请输入联系电话" />
                </Form.Item>
              </div>
            )}

            {currentStep === 1 && (
              <div>
                <Form.Item
                  name="province"
                  label="省份"
                  rules={[{ required: true, message: '请输入省份' }]}
                >
                  <Select placeholder="请选择省份">
                    <Option value="北京市">北京市</Option>
                    <Option value="上海市">上海市</Option>
                    <Option value="广东省">广东省</Option>
                    <Option value="江苏省">江苏省</Option>
                    <Option value="浙江省">浙江省</Option>
                    <Option value="四川省">四川省</Option>
                    <Option value="湖北省">湖北省</Option>
                    <Option value="湖南省">湖南省</Option>
                    <Option value="山东省">山东省</Option>
                    <Option value="河南省">河南省</Option>
                  </Select>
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

                {stationAssignment && (
                  <Card
                    size="small"
                    style={{ marginBottom: 16, backgroundColor: '#e6f7ff' }}
                  >
                    <Space>
                      <CheckCircleOutlined style={{ color: '#1890ff', fontSize: 18 }} />
                      <span><strong>已分配维修站</strong></span>
                    </Space>
                    <div style={{ marginTop: 12 }}>
                      <p><strong>维修站名称：</strong>{stationAssignment.stationName}</p>
                      <p><strong>维修站编码：</strong>{stationAssignment.stationCode}</p>
                      <p><strong>地址：</strong>{stationAssignment.province} {stationAssignment.city} {stationAssignment.district} {stationAssignment.address}</p>
                      <p><strong>联系人：</strong>{stationAssignment.contactPerson}</p>
                      <p><strong>联系电话：</strong>{stationAssignment.contactPhone}</p>
                    </div>
                  </Card>
                )}
              </div>
            )}

            {currentStep === 2 && (
              <div>
                <Form.Item
                  name="faultDescription"
                  label="故障描述"
                  rules={[{ required: true, message: '请输入故障描述' }]}
                >
                  <Input.TextArea placeholder="请详细描述故障现象" rows={4} />
                </Form.Item>

                <Form.Item
                  name="faultCategory"
                  label="故障类别"
                >
                  <Select placeholder="请选择故障类别">
                    <Option value="屏幕问题">屏幕问题</Option>
                    <Option value="电池问题">电池问题</Option>
                    <Option value="摄像头问题">摄像头问题</Option>
                    <Option value="主板问题">主板问题</Option>
                    <Option value="键盘问题">键盘问题</Option>
                    <Option value="音频问题">音频问题</Option>
                    <Option value="充电问题">充电问题</Option>
                    <Option value="其他">其他</Option>
                  </Select>
                </Form.Item>

                <Form.Item
                  name="faultSeverity"
                  label="故障严重程度"
                >
                  <Select placeholder="请选择故障严重程度">
                    <Option value="轻微">轻微</Option>
                    <Option value="中等">中等</Option>
                    <Option value="严重">严重</Option>
                  </Select>
                </Form.Item>

                <Form.Item
                  name="remarks"
                  label="备注信息"
                >
                  <Input.TextArea placeholder="请输入其他备注信息" rows={2} />
                </Form.Item>
              </div>
            )}

            <Divider />

            <Form.Item style={{ marginBottom: 0 }}>
              <Space>
                {currentStep > 0 && (
                  <Button onClick={prevStep}>
                    上一步
                  </Button>
                )}
                {currentStep === 0 && (
                  <Button onClick={checkWarranty}>
                    校验保修
                  </Button>
                )}
                {currentStep === 1 && (
                  <Button onClick={assignStation}>
                    分配维修站
                  </Button>
                )}
                {currentStep < 2 && (
                  <Button type="primary" onClick={nextStep}>
                    下一步
                  </Button>
                )}
                {currentStep === 2 && (
                  <Button type="primary" htmlType="submit">
                    提交申请
                  </Button>
                )}
              </Space>
            </Form.Item>
          </Form>
        </Card>
      ) : (
        <Card>
          <div style={{ textAlign: 'center', padding: '40px 0' }}>
            <CheckCircleOutlined style={{ fontSize: 64, color: '#52c41a' }} />
            <h2 style={{ marginTop: 24, color: '#52c41a' }}>售后申请提交成功！</h2>
            <p style={{ fontSize: 16, color: '#666' }}>您的售后申请已成功提交，请等待维修站处理。</p>

            {submitResult && (
              <Card style={{ marginTop: 24, textAlign: 'left', maxWidth: 500, marginLeft: 'auto', marginRight: 'auto' }}>
                <h3 style={{ marginBottom: 16 }}>申请信息</h3>
                <p><strong>订单编号：</strong>{submitResult.orderNo}</p>
                <p><strong>产品序列号：</strong>{submitResult.serialNumber}</p>
                <p><strong>分配维修站：</strong>{submitResult.stationName}</p>
                <p><strong>当前状态：</strong>
                  <Tag color="orange">{submitResult.status}</Tag>
                </p>
                <p><strong>创建时间：</strong>{submitResult.createdAt}</p>
              </Card>
            )}

            <Button
              type="primary"
              style={{ marginTop: 24 }}
              onClick={resetForm}
            >
              继续提交新申请
            </Button>
          </div>
        </Card>
      )}
    </div>
  )
}

export default OrderSubmit
