import React, { useContext } from 'react';
import { Layout, Button, Dropdown, Avatar, Space } from 'antd';
import { UserOutlined, LogoutOutlined, DashboardOutlined, HomeOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';
import '../styles/Header.scss';

const { Header } = Layout;

export const AppHeader = () => {
  const navigate = useNavigate();
  const { user, logout, isAuthenticated } = useContext(AuthContext);

  const menuItems = [
    {
      key: 'profile',
      label: 'Profile',
      icon: <UserOutlined />
    },
    {
      type: 'divider'
    },
    {
      key: 'logout',
      label: 'Logout',
      icon: <LogoutOutlined />,
      danger: true
    }
  ];

  const handleMenuClick = (e) => {
    if (e.key === 'logout') {
      logout().then(() => {
        navigate('/login');
      });
    } else if (e.key === 'profile') {
      navigate('/profile');
    }
  };

  return (
    <Header className="app-header">
      <div className="header-content">
        <div className="header-brand">
          <HomeOutlined style={{ fontSize: '24px', marginRight: '10px' }} />
          <span>Property Management</span>
        </div>

        <nav className="header-nav">
          <Button type="text" onClick={() => navigate('/')}>
            Browse Properties
          </Button>
          {isAuthenticated && user?.role === 'AGENT' && (
            <Button type="text" onClick={() => navigate('/dashboard')}>
              <DashboardOutlined /> Dashboard
            </Button>
          )}
          {isAuthenticated && user?.role === 'ADMIN' && (
            <Button type="text" onClick={() => navigate('/admin')}>
              <DashboardOutlined /> Admin
            </Button>
          )}
        </nav>

        <div className="header-auth">
          {isAuthenticated && user ? (
            <Dropdown menu={{ items: menuItems, onClick: handleMenuClick }}>
              <Space style={{ cursor: 'pointer' }}>
                <Avatar icon={<UserOutlined />} />
                <span>{user.firstName} {user.lastName}</span>
              </Space>
            </Dropdown>
          ) : (
            <>
              <Button type="text" onClick={() => navigate('/login')}>
                Login
              </Button>
              <Button type="primary" onClick={() => navigate('/signup')}>
                Sign Up
              </Button>
            </>
          )}
        </div>
      </div>
    </Header>
  );
};
