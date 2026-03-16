-- Create ai_intents table
CREATE TABLE ai_intents (
    id uuid DEFAULT uuid_generate_v4() NOT NULL,
    code text NOT NULL,
    name text NOT NULL,
    intent_group text NOT NULL,
    description text NULL,
    is_active bool DEFAULT true NULL,
    created_at timestamptz DEFAULT now() NULL,
    updated_at timestamptz DEFAULT now() NULL,
    CONSTRAINT ai_intents_pkey PRIMARY KEY (id),
    CONSTRAINT ai_intents_code_unique UNIQUE (code)
);

-- Create indexes for better performance
CREATE INDEX idx_ai_intents_code ON ai_intents(code);
CREATE INDEX idx_ai_intents_intent_group ON ai_intents(intent_group);
CREATE INDEX idx_ai_intents_is_active ON ai_intents(is_active);

-- Insert sample AI intents
INSERT INTO ai_intents (code, name, intent_group, description, is_active) VALUES
(
    'transaction',
    'Giao dịch tài chính',
    'financial_operations',
    'Người dùng muốn thực hiện giao dịch tài chính như chi tiêu, thu nhập, ghi nhận giao dịch',
    true
),
(
    'greeting',
    'Chào hỏi',
    'social_interaction',
    'Lời chào hỏi thông thường của người dùng',
    true
),
(
    'financial_question',
    'Câu hỏi tài chính',
    'financial_advice',
    'Câu hỏi về tài chính trong phạm vi Money Care có thể hỗ trợ',
    true
),
(
    'unsupported',
    'Không được hỗ trợ',
    'system',
    'Những message không thuộc phạm vi trả lời của bot',
    true
),
(
    'expense_report',
    'Báo cáo chi tiêu',
    'financial_operations',
    'Người dùng muốn xem báo cáo chi tiêu, thống kê tài chính',
    true
),
(
    'budget_management',
    'Quản lý ngân sách',
    'financial_advice',
    'Người dùng muốn tư vấn về quản lý ngân sách, lập kế hoạch tài chính',
    true
),
(
    'help',
    'Trợ giúp',
    'system',
    'Người dùng cần trợ giúp về cách sử dụng hệ thống',
    true
),
(
    'feedback',
    'Phản hồi',
    'system',
    'Người dùng muốn gửi phản hồi về hệ thống',
    true
);

-- Add comments to table and columns
COMMENT ON TABLE ai_intents IS 'Bảng lưu trữ các loại intent mà AI có thể nhận diện';
COMMENT ON COLUMN ai_intents.id IS 'ID duy nhất của intent';
COMMENT ON COLUMN ai_intents.code IS 'Mã code duy nhất của intent (ví dụ: transaction, greeting)';
COMMENT ON COLUMN ai_intents.name IS 'Tên hiển thị của intent';
COMMENT ON COLUMN ai_intents.intent_group IS 'Nhóm intent (ví dụ: financial_operations, social_interaction)';
COMMENT ON COLUMN ai_intents.description IS 'Mô tả chi tiết về intent';
COMMENT ON COLUMN ai_intents.is_active IS 'Trạng thái hoạt động của intent';
COMMENT ON COLUMN ai_intents.created_at IS 'Thời gian tạo';
COMMENT ON COLUMN ai_intents.updated_at IS 'Thời gian cập nhật cuối';
