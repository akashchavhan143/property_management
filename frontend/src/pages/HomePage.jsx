import React, { useState, useEffect } from 'react';
import { Row, Col, Card, Input, Select, Button, Spin, Empty, message, Pagination } from 'antd';
import { SearchOutlined } from '@ant-design/icons';
import { propertyService } from '../api/propertyService';
import { PropertyCard } from '../components/PropertyCard';
import '../styles/HomePage.scss';

export const HomePage = () => {
  const [properties, setProperties] = useState([]);
  const [loading, setLoading] = useState(false);
  const [pagination, setPagination] = useState({
    current: 1,
    pageSize: 9,
    total: 0
  });

  const [filters, setFilters] = useState({
    city: '',
    propertyType: '',
    minPrice: '',
    maxPrice: '',
    bhk: ''
  });

  useEffect(() => {
    fetchProperties();
  }, [pagination.current]);

  const fetchProperties = async () => {
    setLoading(true);
    try {
      const response = await propertyService.getAllProperties({
        page: pagination.current - 1,
        size: pagination.pageSize,
        sort: 'createdAt,desc'
      });

      setProperties(response.data.content);
      setPagination(prev => ({
        ...prev,
        total: response.data.totalElements
      }));
    } catch (error) {
      message.error('Error loading properties');
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async () => {
    setLoading(true);
    try {
      const searchFilters = {
        page: 0,
        size: pagination.pageSize,
        sort: 'createdAt,desc'
      };

      if (filters.city) searchFilters.city = filters.city;
      if (filters.propertyType) searchFilters.propertyType = filters.propertyType;
      if (filters.minPrice) searchFilters.minPrice = parseFloat(filters.minPrice);
      if (filters.maxPrice) searchFilters.maxPrice = parseFloat(filters.maxPrice);
      if (filters.bhk) searchFilters.bhk = parseInt(filters.bhk);

      const response = await propertyService.searchProperties(searchFilters);

      setProperties(response.data.content);
      setPagination(prev => ({
        ...prev,
        current: 1,
        total: response.data.totalElements
      }));
    } catch (error) {
      message.error('Error searching properties');
    } finally {
      setLoading(false);
    }
  };

  const handleFilterChange = (key, value) => {
    setFilters(prev => ({
      ...prev,
      [key]: value
    }));
  };

  const handleClearFilters = () => {
    setFilters({
      city: '',
      propertyType: '',
      minPrice: '',
      maxPrice: '',
      bhk: ''
    });
    setPagination(prev => ({ ...prev, current: 1 }));
    fetchProperties();
  };

  return (
    <div className="home-page">
      {/* Hero Section */}
      <Card className="hero-section" style={{ marginBottom: '30px' }}>
        <h1>Find Your Dream Property</h1>
        <p>Browse through thousands of properties and find the perfect match for you</p>
      </Card>

      {/* Search & Filter Section */}
      <Card className="search-section" style={{ marginBottom: '30px' }}>
        <Row gutter={[16, 16]}>
          <Col xs={24} sm={12} md={6}>
            <Input
              placeholder="City"
              value={filters.city}
              onChange={(e) => handleFilterChange('city', e.target.value)}
              allowClear
            />
          </Col>

          <Col xs={24} sm={12} md={6}>
            <Select
              placeholder="Property Type"
              value={filters.propertyType}
              onChange={(value) => handleFilterChange('propertyType', value)}
              allowClear
            >
              <Select.Option value="APARTMENT">Apartment</Select.Option>
              <Select.Option value="HOUSE">House</Select.Option>
              <Select.Option value="VILLA">Villa</Select.Option>
              <Select.Option value="TOWNHOUSE">Townhouse</Select.Option>
              <Select.Option value="COMMERCIAL">Commercial</Select.Option>
              <Select.Option value="LAND">Land</Select.Option>
            </Select>
          </Col>

          <Col xs={24} sm={12} md={4}>
            <Input
              type="number"
              placeholder="Min Price"
              value={filters.minPrice}
              onChange={(e) => handleFilterChange('minPrice', e.target.value)}
              allowClear
            />
          </Col>

          <Col xs={24} sm={12} md={4}>
            <Input
              type="number"
              placeholder="Max Price"
              value={filters.maxPrice}
              onChange={(e) => handleFilterChange('maxPrice', e.target.value)}
              allowClear
            />
          </Col>

          <Col xs={24} sm={12} md={4}>
            <Select
              placeholder="BHK"
              value={filters.bhk}
              onChange={(value) => handleFilterChange('bhk', value)}
              allowClear
            >
              <Select.Option value="1">1 BHK</Select.Option>
              <Select.Option value="2">2 BHK</Select.Option>
              <Select.Option value="3">3 BHK</Select.Option>
              <Select.Option value="4">4+ BHK</Select.Option>
            </Select>
          </Col>

          <Col xs={24} sm={12} md={4}>
            <Button type="primary" block onClick={handleSearch} icon={<SearchOutlined />}>
              Search
            </Button>
          </Col>

          <Col xs={24} sm={12} md={2}>
            <Button block onClick={handleClearFilters}>
              Clear
            </Button>
          </Col>
        </Row>
      </Card>

      {/* Properties Grid */}
      <Spin spinning={loading}>
        {properties.length > 0 ? (
          <>
            <Row gutter={[24, 24]} style={{ marginBottom: '30px' }}>
              {properties.map(property => (
                <Col xs={24} sm={12} md={8} key={property.id}>
                  <PropertyCard
                    property={property}
                    onDeleteSuccess={fetchProperties}
                  />
                </Col>
              ))}
            </Row>

            {pagination.total > pagination.pageSize && (
              <Row justify="center" style={{ marginTop: '30px' }}>
                <Pagination
                  current={pagination.current}
                  pageSize={pagination.pageSize}
                  total={pagination.total}
                  onChange={(page) => setPagination(prev => ({ ...prev, current: page }))}
                />
              </Row>
            )}
          </>
        ) : (
          <Empty
            description="No properties found"
            style={{ padding: '50px 0' }}
          />
        )}
      </Spin>
    </div>
  );
};
