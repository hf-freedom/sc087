import React, { useState, useEffect } from 'react'
import { Card, Row, Col, Statistic, Table, Tabs, DatePicker, Select, Button, message, Descriptions, Tag } from 'antd'
import {
  DashboardOutlined,
  ClockCircleOutlined,
  SwapOutlined,
  BarChartOutlined,
  PieChartOutlined,
  ReloadOutlined,
} from '@ant-design/icons'
import axios from 'axios'
import dayjs from 'dayjs'

const { Option } = Select
const { TabPane } = Tabs
const { RangePicker } = DatePicker

function Reports() {
  const [dashboardData, setDashboardData] = useState(null)
  const [monthlyReport, setMonthlyReport] = useState(null)
  const [loading, setLoading] = useState(false)
  const [activeTab, setActiveTab] = useState('dashboard')
  const [selectedMonth, setSelectedMonth] = useState(dayjs().format('YYYY-MM'))
  const [selectedYear, setSelectedYear] = useState(dayjs().format('YYYY'))

  useEffect(() => {
    fetchDashboard()
    fetchMonthlyReport()
  }, [selectedMonth, selectedYear])

  const fetchDashboard = async () => {
    setLoading(true)
    try {
      const response = await axios.get('/api/reports/dashboard')
      setDashboardData(response.data)
    } catch (error) {
      message.error('获取仪表盘数据失败')
      console.error(error)
    } finally {
      setLoading(false)
    }
  }

  const fetchMonthlyReport = async () => {
    try {
      const response = await axios.get(`/api/reports/monthly?yearMonth=${selectedMonth}`)
      setMonthlyReport(response.data)
    } catch (error) {
      message.error('获取月度报表失败')
      console.error(error)
    }
  }

  const getStatusColor = (status) => {
    const colorMap = {
      '良好': 'green',
      '一般': 'blue',
      '需关注': 'orange',
      '需改进': 'red',
    }
    return colorMap[status] || 'default'
  }

  const repairTimeColumns = [
    {
      title: '月份',
      dataIndex: 'month',
      key: 'month',
    },
    {
      title: '平均维修时长(小时)',
      dataIndex: 'avgRepairHours',
      key: 'avgRepairHours',
      render: (hours) => (
        <span style={{ color: hours > 48 ? '#ff4d4f' : '#52c41a', fontWeight: 'bold' }}>
          {hours || 0}
        </span>
      ),
    },
    {
      title: '维修总量',
      dataIndex: 'totalRepairs',
      key: 'totalRepairs',
    },
    {
      title: '超时数量',
      dataIndex: 'overdueCount',
      key: 'overdueCount',
      render: (count) => (
        <span style={{ color: count > 0 ? '#ff4d4f' : '#52c41a' }}>
          {count || 0}
        </span>
      ),
    },
    {
      title: '超时率',
      dataIndex: 'overdueRate',
      key: 'overdueRate',
      render: (rate) => (
        <span style={{ color: rate > 0.1 ? '#ff4d4f' : '#52c41a' }}>
          {((rate || 0) * 100).toFixed(2)}%
        </span>
      ),
    },
  ]

  const exchangeRateColumns = [
    {
      title: '月份',
      dataIndex: 'month',
      key: 'month',
    },
    {
      title: '订单总量',
      dataIndex: 'totalOrders',
      key: 'totalOrders',
    },
    {
      title: '换新数量',
      dataIndex: 'exchangeCount',
      key: 'exchangeCount',
    },
    {
      title: '换新率',
      dataIndex: 'exchangeRate',
      key: 'exchangeRate',
      render: (rate) => (
        <Tag color={rate > 0.3 ? 'red' : 'blue'}>
          {((rate || 0) * 100).toFixed(2)}%
        </Tag>
      ),
    },
    {
      title: '免费换新',
      dataIndex: 'freeExchangeCount',
      key: 'freeExchangeCount',
    },
    {
      title: '付费换新',
      dataIndex: 'paidExchangeCount',
      key: 'paidExchangeCount',
    },
  ]

  const sparePartColumns = [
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
      title: '领用数量',
      dataIndex: 'consumedQuantity',
      key: 'consumedQuantity',
    },
    {
      title: '单价',
      dataIndex: 'unitPrice',
      key: 'unitPrice',
      render: (price) => `¥${price || 0}`,
    },
    {
      title: '总金额',
      dataIndex: 'totalAmount',
      key: 'totalAmount',
      render: (amount) => (
        <span style={{ fontWeight: 'bold' }}>¥{amount || 0}</span>
      ),
    },
    {
      title: '占比',
      dataIndex: 'consumptionRatio',
      key: 'consumptionRatio',
      render: (ratio) => ((ratio || 0) * 100).toFixed(2) + '%',
    },
  ]

  const stationEfficiencyColumns = [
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
      title: '处理订单数',
      dataIndex: 'totalOrders',
      key: 'totalOrders',
    },
    {
      title: '平均处理时长(小时)',
      dataIndex: 'avgProcessHours',
      key: 'avgProcessHours',
      render: (hours) => (
        <span style={{ color: hours > 72 ? '#ff4d4f' : '#52c41a' }}>
          {hours || 0}
        </span>
      ),
    },
    {
      title: '超时订单数',
      dataIndex: 'overdueOrders',
      key: 'overdueOrders',
      render: (count) => (
        <span style={{ color: count > 0 ? '#ff4d4f' : '#52c41a' }}>
          {count || 0}
        </span>
      ),
    },
    {
      title: '完成率',
      dataIndex: 'completionRate',
      key: 'completionRate',
      render: (rate) => (
        <Tag color={rate >= 0.9 ? 'green' : 'orange'}>
          {((rate || 0) * 100).toFixed(1)}%
        </Tag>
      ),
    },
    {
      title: '效率评级',
      dataIndex: 'efficiencyStatus',
      key: 'efficiencyStatus',
      render: (status) => (
        <Tag color={getStatusColor(status)}>{status}</Tag>
      ),
    },
  ]

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <h2 style={{ margin: 0 }}>报表管理</h2>
        <Button
          icon={<ReloadOutlined />}
          onClick={() => {
            fetchDashboard()
            fetchMonthlyReport()
          }}
        >
          刷新数据
        </Button>
      </div>

      <Tabs activeKey={activeTab} onChange={setActiveTab}>
        <TabPane
          tab={<span><DashboardOutlined /> 仪表盘</span>}
          key="dashboard"
        >
          {dashboardData && (
            <div>
              <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
                <Col span={6}>
                  <Card>
                    <Statistic
                      title="产品总数"
                      value={dashboardData.totalProducts || 0}
                      valueStyle={{ color: '#1890ff' }}
                    />
                  </Card>
                </Col>
                <Col span={6}>
                  <Card>
                    <Statistic
                      title="维修站数量"
                      value={dashboardData.totalStations || 0}
                      valueStyle={{ color: '#52c41a' }}
                    />
                  </Card>
                </Col>
                <Col span={6}>
                  <Card>
                    <Statistic
                      title="备件库存"
                      value={dashboardData.totalSpareParts || 0}
                      valueStyle={{ color: '#722ed1' }}
                    />
                  </Card>
                </Col>
                <Col span={6}>
                  <Card>
                    <Statistic
                      title="订单总数"
                      value={dashboardData.totalOrders || 0}
                      valueStyle={{ color: '#fa8c16' }}
                    />
                  </Card>
                </Col>
              </Row>

              <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
                <Col span={6}>
                  <Card style={{ backgroundColor: '#fff7e6' }}>
                    <Statistic
                      title="待处理订单"
                      value={dashboardData.pendingOrders || 0}
                      valueStyle={{ color: '#fa8c16' }}
                      prefix={<ClockCircleOutlined />}
                    />
                  </Card>
                </Col>
                <Col span={6}>
                  <Card style={{ backgroundColor: '#f6ffed' }}>
                    <Statistic
                      title="已完成订单"
                      value={dashboardData.completedOrders || 0}
                      valueStyle={{ color: '#52c41a' }}
                      prefix={<PieChartOutlined />}
                    />
                  </Card>
                </Col>
                <Col span={6}>
                  <Card style={{ backgroundColor: '#fff1f0' }}>
                    <Statistic
                      title="低库存备件"
                      value={dashboardData.lowStockParts || 0}
                      valueStyle={{ color: '#f5222d' }}
                      prefix={<BarChartOutlined />}
                    />
                  </Card>
                </Col>
                <Col span={6}>
                  <Card style={{ backgroundColor: '#e6f7ff' }}>
                    <Statistic
                      title="有效补偿券"
                      value={dashboardData.activeCoupons || 0}
                      valueStyle={{ color: '#1890ff' }}
                      prefix={<SwapOutlined />}
                    />
                  </Card>
                </Col>
              </Row>

              {monthlyReport && (
                <Card title="本月统计概览" style={{ marginBottom: 24 }}>
                  <Descriptions bordered column={4}>
                    <Descriptions.Item label="统计月份">
                      {monthlyReport.yearMonth || selectedMonth}
                    </Descriptions.Item>
                    <Descriptions.Item label="订单总量">
                      {monthlyReport.totalOrders || 0}
                    </Descriptions.Item>
                    <Descriptions.Item label="完成订单">
                      {monthlyReport.completedOrders || 0}
                    </Descriptions.Item>
                    <Descriptions.Item label="进行中">
                      {monthlyReport.inProgressOrders || 0}
                    </Descriptions.Item>
                    <Descriptions.Item label="平均维修时长">
                      {(monthlyReport.avgRepairHours || 0).toFixed(1)} 小时
                    </Descriptions.Item>
                    <Descriptions.Item label="超时订单">
                      <span style={{ color: monthlyReport.overdueOrders > 0 ? '#f5222d' : '#52c41a' }}>
                        {monthlyReport.overdueOrders || 0}
                      </span>
                    </Descriptions.Item>
                    <Descriptions.Item label="换新数量">
                      {monthlyReport.exchangeCount || 0}
                    </Descriptions.Item>
                    <Descriptions.Item label="换新率">
                      <Tag color={monthlyReport.exchangeRate > 0.3 ? 'red' : 'blue'}>
                        {((monthlyReport.exchangeRate || 0) * 100).toFixed(2)}%
                      </Tag>
                    </Descriptions.Item>
                    <Descriptions.Item label="维修费用总计">
                      <span style={{ color: '#f5222d', fontWeight: 'bold' }}>
                        ¥{monthlyReport.totalRepairCost || 0}
                      </span>
                    </Descriptions.Item>
                    <Descriptions.Item label="备件消耗金额">
                      <span style={{ color: '#722ed1', fontWeight: 'bold' }}>
                        ¥{monthlyReport.totalSparePartCost || 0}
                      </span>
                    </Descriptions.Item>
                    <Descriptions.Item label="补偿券金额">
                      <span style={{ color: '#fa8c16', fontWeight: 'bold' }}>
                        ¥{monthlyReport.totalCouponValue || 0}
                      </span>
                    </Descriptions.Item>
                    <Descriptions.Item label="赔付金额">
                      <span style={{ color: '#f5222d', fontWeight: 'bold' }}>
                        ¥{monthlyReport.totalCompensationAmount || 0}
                      </span>
                    </Descriptions.Item>
                  </Descriptions>
                </Card>
              )}
            </div>
          )}
        </TabPane>

        <TabPane
          tab={<span><ClockCircleOutlined /> 维修时效</span>}
          key="repair-time"
        >
          <div style={{ marginBottom: 16, display: 'flex', alignItems: 'center', gap: 16 }}>
            <span>选择月份：</span>
            <Select
              value={selectedMonth}
              onChange={setSelectedMonth}
              style={{ width: 150 }}
            >
              {Array.from({ length: 12 }, (_, i) => {
                const month = dayjs().subtract(i, 'month').format('YYYY-MM')
                return <Option key={month} value={month}>{month}</Option>
              })}
            </Select>
          </div>

          {monthlyReport && (
            <div>
              <Card title="维修时效统计" style={{ marginBottom: 24 }}>
                <Row gutter={[16, 16]}>
                  <Col span={6}>
                    <Statistic
                      title="平均维修时长"
                      value={(monthlyReport.avgRepairHours || 0).toFixed(1)}
                      suffix="小时"
                      valueStyle={{ color: monthlyReport.avgRepairHours > 48 ? '#f5222d' : '#52c41a' }}
                    />
                  </Col>
                  <Col span={6}>
                    <Statistic
                      title="订单总量"
                      value={monthlyReport.totalOrders || 0}
                    />
                  </Col>
                  <Col span={6}>
                    <Statistic
                      title="完成订单"
                      value={monthlyReport.completedOrders || 0}
                      valueStyle={{ color: '#52c41a' }}
                    />
                  </Col>
                  <Col span={6}>
                    <Statistic
                      title="超时订单"
                      value={monthlyReport.overdueOrders || 0}
                      valueStyle={{ color: '#f5222d' }}
                    />
                  </Col>
                </Row>
              </Card>

              {monthlyReport.repairTimeByMonth && monthlyReport.repairTimeByMonth.length > 0 && (
                <Card title="维修时效趋势">
                  <Table
                    columns={repairTimeColumns}
                    dataSource={monthlyReport.repairTimeByMonth}
                    rowKey="month"
                    bordered
                    pagination={false}
                  />
                </Card>
              )}
            </div>
          )}
        </TabPane>

        <TabPane
          tab={<span><SwapOutlined /> 换新率</span>}
          key="exchange-rate"
        >
          <div style={{ marginBottom: 16, display: 'flex', alignItems: 'center', gap: 16 }}>
            <span>选择月份：</span>
            <Select
              value={selectedMonth}
              onChange={setSelectedMonth}
              style={{ width: 150 }}
            >
              {Array.from({ length: 12 }, (_, i) => {
                const month = dayjs().subtract(i, 'month').format('YYYY-MM')
                return <Option key={month} value={month}>{month}</Option>
              })}
            </Select>
          </div>

          {monthlyReport && (
            <div>
              <Card title="换新率统计" style={{ marginBottom: 24 }}>
                <Row gutter={[16, 16]}>
                  <Col span={6}>
                    <Statistic
                      title="换新率"
                      value={((monthlyReport.exchangeRate || 0) * 100).toFixed(2)}
                      suffix="%"
                      valueStyle={{ color: monthlyReport.exchangeRate > 0.3 ? '#f5222d' : '#1890ff' }}
                    />
                  </Col>
                  <Col span={6}>
                    <Statistic
                      title="订单总量"
                      value={monthlyReport.totalOrders || 0}
                    />
                  </Col>
                  <Col span={6}>
                    <Statistic
                      title="换新数量"
                      value={monthlyReport.exchangeCount || 0}
                      valueStyle={{ color: '#722ed1' }}
                    />
                  </Col>
                  <Col span={6}>
                    <Statistic
                      title="免费换新"
                      value={monthlyReport.freeExchangeCount || 0}
                      valueStyle={{ color: '#52c41a' }}
                    />
                  </Col>
                </Row>
              </Card>

              {monthlyReport.exchangeRateByMonth && monthlyReport.exchangeRateByMonth.length > 0 && (
                <Card title="换新率趋势">
                  <Table
                    columns={exchangeRateColumns}
                    dataSource={monthlyReport.exchangeRateByMonth}
                    rowKey="month"
                    bordered
                    pagination={false}
                  />
                </Card>
              )}
            </div>
          )}
        </TabPane>

        <TabPane
          tab={<span><BarChartOutlined /> 备件消耗</span>}
          key="spare-parts"
        >
          <div style={{ marginBottom: 16, display: 'flex', alignItems: 'center', gap: 16 }}>
            <span>选择月份：</span>
            <Select
              value={selectedMonth}
              onChange={setSelectedMonth}
              style={{ width: 150 }}
            >
              {Array.from({ length: 12 }, (_, i) => {
                const month = dayjs().subtract(i, 'month').format('YYYY-MM')
                return <Option key={month} value={month}>{month}</Option>
              })}
            </Select>
          </div>

          {monthlyReport && (
            <div>
              <Card title="备件消耗统计" style={{ marginBottom: 24 }}>
                <Row gutter={[16, 16]}>
                  <Col span={6}>
                    <Statistic
                      title="备件消耗金额"
                      value={monthlyReport.totalSparePartCost || 0}
                      prefix="¥"
                      valueStyle={{ color: '#722ed1' }}
                    />
                  </Col>
                  <Col span={6}>
                    <Statistic
                      title="领用备件种类"
                      value={monthlyReport.sparePartConsumption?.length || 0}
                      valueStyle={{ color: '#1890ff' }}
                    />
                  </Col>
                </Row>
              </Card>

              {monthlyReport.sparePartConsumption && monthlyReport.sparePartConsumption.length > 0 && (
                <Card title="备件消耗明细">
                  <Table
                    columns={sparePartColumns}
                    dataSource={monthlyReport.sparePartConsumption}
                    rowKey="partId"
                    bordered
                  />
                </Card>
              )}
            </div>
          )}
        </TabPane>

        <TabPane
          tab={<span><PieChartOutlined /> 维修站效率</span>}
          key="station-efficiency"
        >
          <div style={{ marginBottom: 16, display: 'flex', alignItems: 'center', gap: 16 }}>
            <span>选择月份：</span>
            <Select
              value={selectedMonth}
              onChange={setSelectedMonth}
              style={{ width: 150 }}
            >
              {Array.from({ length: 12 }, (_, i) => {
                const month = dayjs().subtract(i, 'month').format('YYYY-MM')
                return <Option key={month} value={month}>{month}</Option>
              })}
            </Select>
          </div>

          {monthlyReport && monthlyReport.stationEfficiency && monthlyReport.stationEfficiency.length > 0 && (
            <Card title="维修站效率排名">
              <Table
                columns={stationEfficiencyColumns}
                dataSource={monthlyReport.stationEfficiency}
                rowKey="stationId"
                bordered
              />
            </Card>
          )}
        </TabPane>
      </Tabs>
    </div>
  )
}

export default Reports
