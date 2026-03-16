module.exports = {
  apps: [{
    name: 'expense-ai',
    script: 'java',
    args: [
      '--enable-native-access=ALL-UNNAMED',
      '-jar',
      'target/money-care-expense-ai-3.5.0.jar'
    ],
    cwd: '/root/money-care/money-care-expense-ai',
    instances: 1,
    autorestart: true,
    watch: false,
    max_memory_restart: '1G',
    env: {
      NODE_ENV: 'production',
      SPRING_PROFILES_ACTIVE: 'production'
    },
    error_file: '/root/.pm2/logs/expense-ai-error.log',
    out_file: '/root/.pm2/logs/expense-ai-out.log',
    log_date_format: 'YYYY-MM-DD HH:mm:ss Z',
    merge_logs: true
  }]
};


