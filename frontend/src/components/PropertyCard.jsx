import React, { useState } from 'react';
import { Card, Row, Col, Button, Tag, Badge, message } from 'antd';
import { DollarOutlined, BuildOutlined, PhoneOutlined, MailOutlined, HeatMapOutlined, } from '@ant-design/icons';
import { propertyService } from '../api/propertyService';
import { useNavigate } from 'react-router-dom';
import '../styles/PropertyCard.scss';

export const PropertyCard = ({ property, onDeleteSuccess }) => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);

  const handleDelete = async () => {
    if (window.confirm('Are you sure you want to delete this property?')) {
      setLoading(true);
      try {
        await propertyService.deleteProperty(property.id);
        message.success('Property deleted successfully');
        onDeleteSuccess?.();
      } catch (error) {
        message.error(error.response?.data?.message || 'Error deleting property');
      } finally {
        setLoading(false);
      }
    }
  };

  return (
    <Card
      className="property-card"
      cover={
        property.thumbnailUrl && (
          <div className="property-image">
            <img
              alt={property.title}
              src={property.thumbnailUrl}
              style={{ width: '100%', height: '250px', objectFit: 'cover' }}
            />
            {!property.available && (
              <Badge status="error" text="Not Available" className="availability-badge" />
            )}
          </div>
        )
      }
      hoverable
      onClick={() => navigate(`/property/${property.id}`)}
    >
      <h3>{property.title}</h3>

      <Row gutter={[16, 8]} style={{ marginBottom: '12px' }}>
        <Col span={12}>
          <DollarOutlined /> <strong>${property.price?.toLocaleString()}</strong>
        </Col>
        <Col span={12}>
          <Tag color="blue">{property.propertyType}</Tag>
        </Col>
      </Row>

      <Row gutter={[16, 8]} style={{ marginBottom: '12px' }}>
        <Col span={8}>
          <BuildOutlined /> {property.bhk} BHK
        </Col>
        <Col span={8}>
          {property.areaInSqFt?.toLocaleString()} sqft
        </Col>
        <Col span={8}>
          Bathrooms: {property.bathrooms}
        </Col>
      </Row>

      <Row gutter={[16, 8]} style={{ marginBottom: '12px' }}>
        <Col span={24}>
          <HeatMapOutlined /> {property.city}, {property.state}
        </Col>
      </Row>

      {property.agent && (
        <Row gutter={[16, 8]} style={{ marginTop: '12px', padding: '12px 0', borderTop: '1px solid #f0f0f0' }}>
          <Col span={24}>
            <strong>Agent: {property.agent.firstName} {property.agent.lastName}</strong>
          </Col>
          <Col span={12}>
            <MailOutlined /> {property.agent.email}
          </Col>
          {property.agent.phone && (
            <Col span={12}>
              <PhoneOutlined /> {property.agent.phone}
            </Col>
          )}
        </Row>
      )}

      <Row gutter={[8, 8]} style={{ marginTop: '12px' }}>
        <Col span={12}>
          <Button
            type="primary"
            block
            onClick={(e) => {
              e.stopPropagation();
              navigate(`/property/${property.id}`);
            }}
          >
            View Details
          </Button>
        </Col>
        <Col span={12}>
          <Button
            type="default"
            block
            onClick={(e) => {
              e.stopPropagation();
              message.info('Contact agent for inquiries');
            }}
          >
            Inquire
          </Button>
        </Col>
      </Row>
    </Card>
  );
};
