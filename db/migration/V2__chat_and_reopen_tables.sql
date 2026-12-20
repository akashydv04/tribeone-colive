-- Migration V2: Ticket Chat and Reopen Tables
-- Creates tables for ticket-based chat and ticket reopening functionality

-- Ticket conversations table
CREATE TABLE IF NOT EXISTS ticket_conversations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    ticket_type VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    INDEX idx_conv_ticket_id_type (ticket_id, ticket_type),
    INDEX idx_conv_is_active (is_active)
) ENGINE=InnoDB;

-- Ticket messages table
CREATE TABLE IF NOT EXISTS ticket_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    message_text TEXT NOT NULL,
    message_type VARCHAR(20) NOT NULL DEFAULT 'TEXT',
    status VARCHAR(20) NOT NULL DEFAULT 'SENT',
    created_at DATETIME NOT NULL,
    read_at DATETIME NULL,
    INDEX idx_msg_conversation_id (conversation_id),
    INDEX idx_msg_sender_id (sender_id),
    INDEX idx_msg_created_at (created_at),
    INDEX idx_msg_status (status),
    CONSTRAINT fk_msg_conversation FOREIGN KEY (conversation_id) REFERENCES ticket_conversations(id)
) ENGINE=InnoDB;

-- Message read status table
CREATE TABLE IF NOT EXISTS message_read_status (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    message_id BIGINT NOT NULL,
    reader_id BIGINT NOT NULL,
    read_at DATETIME NOT NULL,
    INDEX idx_read_message_id (message_id),
    INDEX idx_read_reader_id (reader_id),
    CONSTRAINT fk_read_message FOREIGN KEY (message_id) REFERENCES ticket_messages(id)
) ENGINE=InnoDB;

-- Ticket reopen history table
CREATE TABLE IF NOT EXISTS ticket_reopen_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    ticket_type VARCHAR(20) NOT NULL,
    previous_status VARCHAR(20) NOT NULL,
    new_status VARCHAR(20) NOT NULL,
    reopened_by BIGINT NOT NULL,
    reopen_reason VARCHAR(1000),
    reopened_at DATETIME NOT NULL,
    INDEX idx_reopen_ticket_id_type (ticket_id, ticket_type),
    INDEX idx_reopened_by (reopened_by),
    INDEX idx_reopened_at (reopened_at)
) ENGINE=InnoDB;

-- Unread message counts table
CREATE TABLE IF NOT EXISTS unread_message_counts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    ticket_type VARCHAR(20) NOT NULL,
    user_id BIGINT NOT NULL,
    unread_count BIGINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_unread_ticket_type_user (ticket_id, ticket_type, user_id),
    INDEX idx_unread_user_id (user_id),
    INDEX idx_unread_ticket_id_type (ticket_id, ticket_type)
) ENGINE=InnoDB;

-- Update ServiceRequest statuses to standardized values
-- Existing data with 'Pending' or 'Completed' will remain as-is
-- New tickets should use: OPEN, IN_PROGRESS, RESOLVED, CLOSED, REOPENED

-- Update TenantRaiseComplaintDetails statuses to standardized values
-- Existing data with 'Pending', 'Resolved', 'Rejected' will remain as-is
-- New complaints should use: OPEN, IN_PROGRESS, RESOLVED, CLOSED, REOPENED