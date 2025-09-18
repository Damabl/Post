-- Create tasks table
CREATE TABLE IF NOT EXISTS tasks (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    description TEXT NOT NULL,
    deadline_date DATE,
    status INTEGER NOT NULL DEFAULT 0 CHECK (status IN (0, 1, 2, 3)),
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_tasks_user_id ON tasks(user_id);
CREATE INDEX IF NOT EXISTS idx_tasks_status ON tasks(status);
CREATE INDEX IF NOT EXISTS idx_tasks_deadline_date ON tasks(deadline_date);

-- Add comments for status values
COMMENT ON COLUMN tasks.status IS '0 - created, 1 - in progress, 2 - done, 3 - failed';

-- Insert sample data (assuming users with IDs 1, 2, 3 exist)
INSERT INTO tasks (title, description, deadline_date, status, user_id) VALUES 
('Complete project documentation', 'Write comprehensive documentation for the microservices project', '2024-12-31', 0, 1),
('Review code', 'Code review for all modules', '2024-12-15', 1, 2),
('Setup CI/CD pipeline', 'Configure automated deployment pipeline', '2024-12-20', 2, 3),
('Database optimization', 'Optimize database queries and indexes', '2024-12-25', 0, 1)
ON CONFLICT DO NOTHING;


