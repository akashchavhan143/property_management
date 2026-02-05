import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { Card, Row, Col, Image, Button, Spin, message, Carousel, Tag } from 'antd';
import {  DollarOutlined, PhoneOutlined, MailOutlined, HeatMapOutlined } from '@ant-design/icons';
import { propertyService } from '../api/propertyService';
import '../styles/PropertyDetailPage.scss';

export const PropertyDetailPage = () => {
  const { id } = useParams();
  const [property, setProperty] = useState(null);
  const [loading, setLoading] = useState(true);
  const [images, setImages] = useState([]);

  useEffect(() => {
    fetchProperty();
  }, [id]);

  const fetchProperty = async () => {
    setLoading(true);
    try {
      const response = await propertyService.getPropertyById(id);
      setProperty(response.data);

      // In a real app, you would fetch images separately
      if (response.data.thumbnailUrl) {
        setImages([
          {
            url: response.data.thumbnailUrl,
            alt: 'Thumbnail'
          }
        ]);
      }
    } catch (error) {
      message.error('Error loading property details');
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <Spin />;
  if (!property) return <p>Property not found</p>;

  const amenitiesList = property.amenities ? property.amenities.split(',').map(a => a.trim()) : [];

  return (
    <div className="property-detail-page">
      <Row gutter={[24, 24]}>
        {/* Image Gallery */}
        <Col xs={24} md={14}>
          <Card>
            {images.length > 0 && (
              <Carousel autoplay>
                {images.map((img, idx) => (
                  <div key={idx}>
                    <Image src={img.url} alt={img.alt} style={{ width: '100%', maxHeight: '500px', objectFit: 'cover' }} />
                  </div>
                ))}
              </Carousel>
            )}
          </Card>
        </Col>

        {/* Property Info */}
        <Col xs={24} md={10}>
          <Card>
            <h1>{property.title}</h1>

            <h2 style={{ color: '#1890ff', marginTop: '20px', marginBottom: '20px' }}>
              <DollarOutlined /> ${property.price?.toLocaleString()}
            </h2>

            <Row gutter={[16, 16]}>
              <Col span={12}>
                <h4>Property Type</h4>
                <Tag color="blue">{property.propertyType}</Tag>
              </Col>
              <Col span={12}>
                <h4>Availability</h4>
                <Tag color={property.available ? 'green' : 'red'}>
                  {property.available ? 'Available' : 'Not Available'}
                </Tag>
              </Col>
            </Row>

            <Row gutter={[16, 16]} style={{ marginTop: '20px' }}>
              <Col span={12}>
                <h4>BHK</h4>
                <p>{property.bhk} Bedrooms</p>
              </Col>
              <Col span={12}>
                <h4>Area</h4>
                <p>{property.areaInSqFt?.toLocaleString()} sqft</p>
              </Col>
              <Col span={12}>
                <h4>Bathrooms</h4>
                <p>{property.bathrooms}</p>
              </Col>
              <Col span={12}>
                <h4>Parking</h4>
                <p>{property.parking ? 'Yes' : 'No'}</p>
              </Col>
              <Col span={12}>
                <h4>Furnished</h4>
                <p>{property.furnished ? 'Yes' : 'No'}</p>
              </Col>
            </Row>

            <Row gutter={[16, 16]} style={{ marginTop: '20px' }}>
              <Col span={24}>
                <h4>Location</h4>
                <p>
                  <HeatMapOutlined /> {property.address}, {property.city}, {property.state} {property.zipCode}
                </p>
              </Col>
            </Row>

            <Button type="primary" size="large" block style={{ marginTop: '20px' }}>
              View on Map
            </Button>
          </Card>
        </Col>
      </Row>

      {/* Description */}
      {property.description && (
        <Card style={{ marginTop: '24px' }}>
          <h3>Description</h3>
          <p>{property.description}</p>
        </Card>
      )}

      {/* Amenities */}
      {amenitiesList.length > 0 && (
        <Card style={{ marginTop: '24px' }}>
          <h3>Amenities</h3>
          <Row gutter={[16, 16]}>
            {amenitiesList.map((amenity, idx) => (
              <Col xs={24} sm={12} md={8} key={idx}>
                <Tag color="cyan">{amenity}</Tag>
              </Col>
            ))}
          </Row>
        </Card>
      )}

      {/* Agent Info */}
      {property.agent && (
        <Card style={{ marginTop: '24px' }}>
          <h3>Contact Agent</h3>
          <Row gutter={[16, 16]}>
            <Col span={24}>
              <h4>{property.agent.firstName} {property.agent.lastName}</h4>
            </Col>
            <Col span={12}>
              <MailOutlined /> {property.agent.email}
            </Col>
            {property.agent.phone && (
              <Col span={12}>
                <PhoneOutlined /> {property.agent.phone}
              </Col>
            )}
            <Col span={24}>
              <Button type="primary" size="large" block>
                Contact Agent
              </Button>
            </Col>
          </Row>
        </Card>
      )}
    </div>
  );
};
