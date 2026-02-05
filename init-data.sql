-- Initial Setup Script for Science Blog
-- Run this after the application creates the tables

-- 1. Create Admin User
-- Password is "admin123" (BCrypt encoded)
INSERT INTO users (username, email, password, role, created_date)
VALUES (
    'admin',
    'admin@scienceblog.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'ADMIN',
    CURRENT_TIMESTAMP
);

-- 2. Create Categories
INSERT INTO categories (name, slug, description) VALUES
('Nuclear Energy', 'nuclear-energy', 'Articles about nuclear energy, reactors, and nuclear technology'),
('Quantum Computing', 'quantum-computing', 'Exploring quantum mechanics and quantum computers'),
('Artificial Intelligence', 'artificial-intelligence', 'AI, machine learning, and neural networks'),
('Space Science', 'space-science', 'Astronomy, astrophysics, and space exploration'),
('Biotechnology', 'biotechnology', 'Genetic engineering, CRISPR, and biotech innovations'),
('Climate Science', 'climate-science', 'Climate change, environmental science, and sustainability');

-- 3. Create Sample Articles
INSERT INTO articles (title, slug, content, excerpt, category_id, author, is_published, published_date, view_count, tags)
VALUES 
(
    'The Future of Nuclear Energy',
    'future-of-nuclear-energy',
    '<h2>Introduction</h2><p>Nuclear energy is experiencing a renaissance with new reactor designs and safety features...</p><h2>Small Modular Reactors</h2><p>SMRs represent the next generation of nuclear technology...</p>',
    'Exploring the latest developments in nuclear energy technology and small modular reactors.',
    (SELECT id FROM categories WHERE slug = 'nuclear-energy'),
    'Dr. Sarah Johnson',
    true,
    CURRENT_TIMESTAMP,
    0,
    'nuclear, energy, SMR, reactors'
),
(
    'Quantum Computing Explained',
    'quantum-computing-explained',
    '<h2>What is Quantum Computing?</h2><p>Quantum computers use quantum bits or qubits that can exist in multiple states simultaneously...</p><h2>Applications</h2><p>From drug discovery to cryptography, quantum computing promises revolutionary changes...</p>',
    'A comprehensive guide to understanding quantum computing and its potential applications.',
    (SELECT id FROM categories WHERE slug = 'quantum-computing'),
    'Prof. Michael Chen',
    true,
    CURRENT_TIMESTAMP - INTERVAL ''5 days'',
    15,
    'quantum, computing, qubits, technology'
),
(
    'AI in Healthcare: Transforming Medicine',
    'ai-in-healthcare',
    '<h2>The AI Revolution</h2><p>Artificial intelligence is revolutionizing healthcare through improved diagnostics and personalized treatment...</p>',
    'How artificial intelligence is changing the landscape of modern medicine.',
    (SELECT id FROM categories WHERE slug = 'artificial-intelligence'),
    'Dr. Emily Rodriguez',
    true,
    CURRENT_TIMESTAMP - INTERVAL ''10 days'',
    23,
    'AI, healthcare, medicine, diagnostics'
),
(
    'Journey to Mars: The Next Frontier',
    'journey-to-mars',
    '<h2>Mars Missions</h2><p>Multiple space agencies are planning missions to Mars, with the goal of eventual human colonization...</p>',
    'An overview of current and future missions to the Red Planet.',
    (SELECT id FROM categories WHERE slug = 'space-science'),
    'Dr. James Wilson',
    true,
    CURRENT_TIMESTAMP - INTERVAL ''3 days'',
    42,
    'mars, space, exploration, NASA'
);

-- 4. Verify data
SELECT 'Users created:' as info, COUNT(*) as count FROM users;
SELECT 'Categories created:' as info, COUNT(*) as count FROM categories;
SELECT 'Articles created:' as info, COUNT(*) as count FROM articles;
