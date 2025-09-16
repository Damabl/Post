-- Add priority column to tasks table
ALTER TABLE tasks ADD COLUMN IF NOT EXISTS priority VARCHAR(20) DEFAULT 'MEDIUM' CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT'));

-- Update existing tasks with priorities
UPDATE tasks SET priority = 'HIGH' WHERE title = 'Complete project documentation';
UPDATE tasks SET priority = 'MEDIUM' WHERE title = 'Review code';
UPDATE tasks SET priority = 'HIGH' WHERE title = 'Setup CI/CD pipeline';
UPDATE tasks SET priority = 'LOW' WHERE title = 'Database optimization';

-- Create index on priority for better performance
CREATE INDEX IF NOT EXISTS idx_tasks_priority ON tasks(priority);

-- Add comment for priority column
COMMENT ON COLUMN tasks.priority IS 'Task priority: LOW, MEDIUM, HIGH, URGENT';

