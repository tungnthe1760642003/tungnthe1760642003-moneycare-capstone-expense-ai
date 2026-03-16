-- Create txn_type enum if it doesn't exist
DO $$ 
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'txn_type') THEN
        CREATE TYPE public.txn_type AS ENUM ('income', 'expense', 'transfer');
    END IF;
END $$;
