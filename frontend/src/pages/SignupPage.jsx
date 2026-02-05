import React, { useState, useContext } from 'react';
import { Form, Input, Button, Card, Select, message, Spin } from 'antd';
import { useNavigate, Link } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';
import '../styles/Auth.scss';

export const SignupPage = () => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();
  const { signup } = useContext(AuthContext);

  const onFinish = async (values) => {
    setLoading(true);
    try {
      await signup({
        email: values.email,
        password: values.password,
        firstName: values.firstName,
        lastName: values.lastName,
        phone: values.phone,
        role: values.role
      });
      message.success('Account created successfully!');
      navigate('/');
    } catch (error) {
      message.error(error.response?.data?.message || 'Signup failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <Card className="auth-card" title="Create Your Account">
        <Spin spinning={loading}>
          <Form
            form={form}
            layout="vertical"
            onFinish={onFinish}
          >
            <Form.Item
              label="First Name"
              name="firstName"
              rules={[
                { required: true, message: 'Please input your first name!' }
              ]}
            >
              <Input placeholder="John" />
            </Form.Item>

            <Form.Item
              label="Last Name"
              name="lastName"
              rules={[
                { required: true, message: 'Please input your last name!' }
              ]}
            >
              <Input placeholder="Doe" />
            </Form.Item>

            <Form.Item
              label="Email"
              name="email"
              rules={[
                { required: true, message: 'Please input your email!' },
                { type: 'email', message: 'Please enter a valid email!' }
              ]}
            >
              <Input type="email" placeholder="your@email.com" />
            </Form.Item>

            <Form.Item
              label="Phone"
              name="phone"
            >
              <Input placeholder="+1 (555) 123-4567" />
            </Form.Item>

            <Form.Item
              label="Password"
              name="password"
              rules={[
                { required: true, message: 'Please input your password!' },
                { min: 8, message: 'Password must be at least 8 characters' }
              ]}
            >
              <Input.Password placeholder="Enter a strong password" />
            </Form.Item>

            <Form.Item
              label="Account Type"
              name="role"
              rules={[
                { required: true, message: 'Please select an account type!' }
              ]}
            >
              <Select placeholder="Select your role">
                <Select.Option value="BUYER">Buyer</Select.Option>
                <Select.Option value="SELLER">Seller</Select.Option>
                <Select.Option value="AGENT">Real Estate Agent</Select.Option>
              </Select>
            </Form.Item>

            <Form.Item>
              <Button type="primary" htmlType="submit" block size="large">
                Create Account
              </Button>
            </Form.Item>
          </Form>

          <p style={{ textAlign: 'center' }}>
            Already have an account? <Link to="/login">Login here</Link>
          </p>
        </Spin>
      </Card>
    </div>
  );
};
