import React, { useState } from 'react'
import { BrowserRouter, Routes, Route, Link } from 'react-router-dom'
import { Layout, Menu, theme } from 'antd'
import {
  DashboardOutlined,
  ProductOutlined,
  ShopOutlined,
  ToolOutlined,
  FileTextOutlined,
  SwapOutlined,
  TruckOutlined,
  GiftOutlined,
  BarChartOutlined,
} from '@ant-design/icons'
import Dashboard from './pages/Dashboard'
import Products from './pages/Products'
import Stations from './pages/Stations'
import SpareParts from './pages/SpareParts'
import Orders from './pages/Orders'
import OrderSubmit from './pages/OrderSubmit'
import Exchanges from './pages/Exchanges'
import Shipping from './pages/Shipping'
import Coupons from './pages/Coupons'
import Reports from './pages/Reports'

const { Header, Sider, Content } = Layout

function App() {
  const [collapsed, setCollapsed] = useState(false)
  const {
    token: { colorBgContainer, borderRadiusLG },
  } = theme.useToken()

  const menuItems = [
    {
      key: '/',
      icon: <DashboardOutlined />,
      label: <Link to="/">仪表盘</Link>,
    },
    {
      key: '/products',
      icon: <ProductOutlined />,
      label: <Link to="/products">产品管理</Link>,
    },
    {
      key: '/stations',
      icon: <ShopOutlined />,
      label: <Link to="/stations">维修站管理</Link>,
    },
    {
      key: '/spare-parts',
      icon: <ToolOutlined />,
      label: <Link to="/spare-parts">备件管理</Link>,
    },
    {
      key: '/orders',
      icon: <FileTextOutlined />,
      label: <Link to="/orders">售后订单</Link>,
    },
    {
      key: '/order-submit',
      icon: <FileTextOutlined />,
      label: <Link to="/order-submit">提交售后</Link>,
    },
    {
      key: '/exchanges',
      icon: <SwapOutlined />,
      label: <Link to="/exchanges">换新管理</Link>,
    },
    {
      key: '/shipping',
      icon: <TruckOutlined />,
      label: <Link to="/shipping">邮寄管理</Link>,
    },
    {
      key: '/coupons',
      icon: <GiftOutlined />,
      label: <Link to="/coupons">补偿券管理</Link>,
    },
    {
      key: '/reports',
      icon: <BarChartOutlined />,
      label: <Link to="/reports">报表管理</Link>,
    },
  ]

  return (
    <BrowserRouter>
      <Layout style={{ minHeight: '100vh' }}>
        <Sider collapsible collapsed={collapsed} onCollapse={(value) => setCollapsed(value)}>
          <div style={{ height: 32, margin: 16, background: 'rgba(255, 255, 255, 0.2)', color: 'white', textAlign: 'center', lineHeight: '32px', fontWeight: 'bold', fontSize: collapsed ? 10 : 14 }}>
            {collapsed ? '售后' : '售后管理系统'}
          </div>
          <Menu theme="dark" defaultSelectedKeys={['/']} mode="inline" items={menuItems} />
        </Sider>
        <Layout>
          <Header style={{ padding: 0, background: colorBgContainer }}>
            <h2 style={{ margin: 0, paddingLeft: 24, lineHeight: '64px' }}>电子产品售后保修管理系统</h2>
          </Header>
          <Content
            style={{
              margin: '24px 16px',
              padding: 24,
              minHeight: 280,
              background: colorBgContainer,
              borderRadius: borderRadiusLG,
            }}
          >
            <Routes>
              <Route path="/" element={<Dashboard />} />
              <Route path="/products" element={<Products />} />
              <Route path="/stations" element={<Stations />} />
              <Route path="/spare-parts" element={<SpareParts />} />
              <Route path="/orders" element={<Orders />} />
              <Route path="/order-submit" element={<OrderSubmit />} />
              <Route path="/exchanges" element={<Exchanges />} />
              <Route path="/shipping" element={<Shipping />} />
              <Route path="/coupons" element={<Coupons />} />
              <Route path="/reports" element={<Reports />} />
            </Routes>
          </Content>
        </Layout>
      </Layout>
    </BrowserRouter>
  )
}

export default App
