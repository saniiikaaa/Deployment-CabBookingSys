-- Run this query in MySQL Workbench to see ALL notification data properly formatted

USE notification_db;

-- Show all columns with proper formatting
SELECT 
    id,
    user_id,
    recipient,
    type,
    channel,
    subject,
    LEFT(message, 50) as message_preview,
    status,
    error_message,
    ride_id,
    driver_id,
    created_at,
    sent_at
FROM notifications
ORDER BY id DESC;

-- Count of notifications by status
SELECT 
    status,
    COUNT(*) as count
FROM notifications
GROUP BY status;

-- Show the most recent notification with FULL details
SELECT * FROM notifications 
ORDER BY id DESC 
LIMIT 1;

-- Check for any NULL values in critical fields
SELECT 
    id,
    CASE WHEN user_id IS NULL THEN 'NULL' ELSE CAST(user_id AS CHAR) END as user_id,
    CASE WHEN recipient IS NULL THEN 'NULL' ELSE recipient END as recipient,
    CASE WHEN type IS NULL THEN 'NULL' ELSE type END as type,
    CASE WHEN channel IS NULL THEN 'NULL' ELSE channel END as channel,
    CASE WHEN subject IS NULL THEN 'NULL' ELSE subject END as subject,
    CASE WHEN status IS NULL THEN 'NULL' ELSE status END as status,
    CASE WHEN ride_id IS NULL THEN 'NULL' ELSE CAST(ride_id AS CHAR) END as ride_id,
    CASE WHEN driver_id IS NULL THEN 'NULL (Expected)' ELSE CAST(driver_id AS CHAR) END as driver_id
FROM notifications
ORDER BY id DESC;
