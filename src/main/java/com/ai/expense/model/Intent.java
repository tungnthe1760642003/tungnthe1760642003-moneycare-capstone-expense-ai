package com.ai.expense.model;

/**
 * Enum định nghĩa các loại intent mà bot có thể nhận diện
 */
public enum Intent {
    /**
     * Người dùng muốn thực hiện giao dịch (chi tiêu, thu nhập)
     */
    TRANSACTION("transaction", "Giao dịch tài chính"),
    
    /**
     * Lời chào hỏi thông thường
     */
    GREETING("greeting", "Chào hỏi"),
    
    /**
     * Câu hỏi về tài chính trong phạm vi Money Care có thể hỗ trợ
     */
    FINANCIAL_QUESTION("financial_question", "Câu hỏi tài chính"),
    
    /**
     * Những message không thuộc phạm vi trả lời của bot
     */
    UNSUPPORTED("unsupported", "Không được hỗ trợ");

    private final String code;
    private final String description;

    Intent(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Tìm intent theo code
     */
    public static Intent fromCode(String code) {
        for (Intent intent : values()) {
            if (intent.code.equals(code)) {
                return intent;
            }
        }
        return UNSUPPORTED; // Default fallback
    }

    /**
     * Kiểm tra xem intent có được hỗ trợ không
     */
    public boolean isSupported() {
        return this != UNSUPPORTED;
    }
}
