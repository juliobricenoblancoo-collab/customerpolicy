CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    document VARCHAR(50),
    email VARCHAR(100)
);

CREATE TABLE policies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT,
    type VARCHAR(50),
    coverage VARCHAR(50),
    premium DOUBLE,
    status VARCHAR(20)
);