import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { Layout } from 'antd';
import { AuthProvider } from './context/AuthContext';
import { ProtectedRoute } from './routes/ProtectedRoute';
import { AppHeader } from './components/Header';

// Pages
import { HomePage } from './pages/HomePage';
import { LoginPage } from './pages/LoginPage';
import { SignupPage } from './pages/SignupPage';
import { PropertyDetailPage } from './pages/PropertyDetailPage';

// Styles
import './App.scss';

const { Content, Footer } = Layout;

function App() {
  return (
    <AuthProvider>
      <Router>
        <Layout className="app-layout">
          <AppHeader />

          <Content className="app-content">
            <Routes>
              <Route path="/" element={<HomePage />} />
              <Route path="/login" element={<LoginPage />} />
              <Route path="/signup" element={<SignupPage />} />
              <Route path="/property/:id" element={<PropertyDetailPage />} />

              {/* Protected Routes */}
              <Route path="/dashboard" element={
                <ProtectedRoute requiredRole="AGENT">
                  <div>Agent Dashboard Coming Soon</div>
                </ProtectedRoute>
              } />

              <Route path="*" element={<Navigate to="/" />} />
            </Routes>
          </Content>

          <Footer style={{ textAlign: 'center', backgroundColor: '#f0f2f5', marginTop: '50px' }}>
            <p>&copy; 2024 Property Management. All rights reserved.</p>
            <p>Built with React, Spring Boot & Ant Design</p>
          </Footer>
        </Layout>
      </Router>
    </AuthProvider>
  );
}

export default App;
