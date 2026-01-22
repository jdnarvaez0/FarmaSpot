-- Enable PostGIS extension
CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Pharmacies table
CREATE TABLE IF NOT EXISTS pharmacies (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    address VARCHAR(255) NOT NULL,
    neighborhood VARCHAR(100),
    city VARCHAR(100) DEFAULT 'CABA',
    province VARCHAR(100) DEFAULT 'Buenos Aires',
    phone VARCHAR(50),
    location GEOGRAPHY(Point, 4326),
    is_24_hours BOOLEAN DEFAULT FALSE,
    source_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Shifts table
CREATE TABLE IF NOT EXISTS shifts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    pharmacy_id UUID REFERENCES pharmacies(id) ON DELETE CASCADE,
    shift_date DATE NOT NULL,
    start_time TIME DEFAULT '08:30',
    end_time TIME DEFAULT '08:30',
    status VARCHAR(50) DEFAULT 'SCHEDULED',
    source VARCHAR(255),
    created_at TIMESTAMP DEFAULT NOW(),
    UNIQUE(pharmacy_id, shift_date)
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_pharmacy_location ON pharmacies USING GIST(location);
CREATE INDEX IF NOT EXISTS idx_pharmacy_neighborhood ON pharmacies(neighborhood);
CREATE INDEX IF NOT EXISTS idx_pharmacy_name ON pharmacies(name);
CREATE INDEX IF NOT EXISTS idx_shift_date ON shifts(shift_date);
CREATE INDEX IF NOT EXISTS idx_shift_pharmacy ON shifts(pharmacy_id);

-- Sample CABA neighborhoods for reference
CREATE TABLE IF NOT EXISTS neighborhoods (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    slug VARCHAR(100) UNIQUE NOT NULL
);

INSERT INTO neighborhoods (name, slug) VALUES
    ('Almagro', 'almagro'),
    ('Balvanera', 'balvanera'),
    ('Barracas', 'barracas'),
    ('Belgrano', 'belgrano'),
    ('Boedo', 'boedo'),
    ('Caballito', 'caballito'),
    ('Colegiales', 'colegiales'),
    ('Constitución', 'constitucion'),
    ('Devoto', 'devoto'),
    ('Flores', 'flores'),
    ('Floresta', 'floresta'),
    ('Liniers', 'liniers'),
    ('Lugano', 'lugano'),
    ('Mataderos', 'mataderos'),
    ('Núñez', 'nunez'),
    ('Palermo', 'palermo'),
    ('Puerto Madero', 'puerto-madero'),
    ('Recoleta', 'recoleta'),
    ('Saavedra', 'saavedra'),
    ('Villa Crespo', 'villa-crespo'),
    ('Villa del Parque', 'villa-del-parque'),
    ('Villa Luro', 'villa-luro'),
    ('Villa Urquiza', 'villa-urquiza')
ON CONFLICT (slug) DO NOTHING;
