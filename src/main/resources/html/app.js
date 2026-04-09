class GameClient {
    constructor() {
        this.ws = null;
        this.players = new Map();
        this.currentRound = 0;
        this.currentPhase = '';
        this.init();
    }

    init() {
        this.connect();
        this.setupEventListeners();
    }

    connect() {
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
        const wsUrl = `${protocol}//${window.location.host}/ws`;
        
        console.log('正在连接到 WebSocket 服务器:', wsUrl);
        
        this.ws = new WebSocket(wsUrl);
        
        this.ws.onopen = () => {
            console.log('WebSocket 连接成功');
            this.updateConnectionStatus(true);
            this.addLogEntry('system', '已成功连接到游戏服务器');
        };

        this.ws.onmessage = (event) => {
            try {
                const message = JSON.parse(event.data);
                this.handleMessage(message);
            } catch (error) {
                console.error('解析消息失败:', error);
                this.addLogEntry('error', `消息解析错误: ${error.message}`);
            }
        };

        this.ws.onclose = (event) => {
            console.log('WebSocket 连接关闭:', event.code, event.reason);
            this.updateConnectionStatus(false);
            this.addLogEntry('error', `连接已关闭: ${event.reason || '未知原因'}`);
            
            // 重连逻辑
            const reconnectDelay = Math.min(30000, (this.reconnectAttempt || 0) * 1000);
            this.reconnectAttempt = (this.reconnectAttempt || 0) + 1;
            
            console.log(`将在 ${reconnectDelay}ms 后尝试重连`);
            this.addLogEntry('system', `将在 ${reconnectDelay}ms 后尝试重连...`);
            
            setTimeout(() => this.connect(), reconnectDelay);
        };

        this.ws.onerror = (error) => {
            console.error('WebSocket 错误:', error);
            this.addLogEntry('error', `连接错误: ${error.message || '未知错误'}`);
        };
    }

    handleMessage(message) {
        console.log('收到消息:', message);
        switch(message.type) {
            case 'game_start':
                console.log('游戏开始:', message.data);
                this.handleGameStart(message.data);
                break;
            case 'round_start':
                console.log('回合开始:', message.data);
                this.handleRoundStart(message.data);
                break;
            case 'phase_change':
                console.log('阶段变化:', message.data);
                this.handlePhaseChange(message.data);
                break;
            case 'player_action':
                console.log('玩家动作:', message.data);
                this.handlePlayerAction(message.data);
                break;
            case 'moderator_message':
                console.log('主持人消息:', message.data);
                this.addLogEntry('moderator', message.data.message);
                break;
            case 'player_speak':
                console.log('玩家发言:', message.data);
                this.addLogEntry('player', `[${message.data.player}] ${message.data.message}`);
                break;
            case 'player_status':
                console.log('玩家状态:', message.data);
                this.updatePlayerStatus(message.data);
                break;
            case 'game_end':
                console.log('游戏结束:', message.data);
                this.handleGameEnd(message.data);
                break;
            default:
                console.log('未知消息类型:', message.type);
        }
    }

    handleGameStart(data) {
        try {
            this.addLogEntry('system', '游戏开始！');
            this.initializePlayers(data.players);
        } catch (error) {
            console.error('处理游戏开始事件失败:', error);
            this.addLogEntry('error', `处理游戏开始事件失败: ${error.message}`);
        }
    }

    handleRoundStart(data) {
        try {
            this.currentRound = data.round;
            const roundElement = document.getElementById('round');
            if (roundElement) {
                roundElement.textContent = `第 ${data.round} 轮`;
            }
            this.addLogEntry('system', `=== 第 ${data.round} 轮 ===`);
        } catch (error) {
            console.error('处理回合开始事件失败:', error);
            this.addLogEntry('error', `处理回合开始事件失败: ${error.message}`);
        }
    }

    handlePhaseChange(data) {
        try {
            this.currentPhase = data.phase;
            const phaseElement = document.getElementById('phase');
            if (phaseElement) {
                phaseElement.textContent = data.phase;
            }
            this.addLogEntry('system', `阶段切换: ${data.phase}`);
        } catch (error) {
            console.error('处理阶段变化事件失败:', error);
            this.addLogEntry('error', `处理阶段变化事件失败: ${error.message}`);
        }
    }

    handlePlayerAction(data) {
        try {
            this.addLogEntry('player', `[${data.player}] ${data.action}: ${data.detail}`);
        } catch (error) {
            console.error('处理玩家动作事件失败:', error);
            this.addLogEntry('error', `处理玩家动作事件失败: ${error.message}`);
        }
    }

    handleGameEnd(data) {
        try {
            this.addLogEntry('system', `游戏结束！${data.result}`);
        } catch (error) {
            console.error('处理游戏结束事件失败:', error);
            this.addLogEntry('error', `处理游戏结束事件失败: ${error.message}`);
        }
    }

    initializePlayers(players) {
        try {
            const grid = document.getElementById('players-grid');
            if (!grid) {
                throw new Error('找不到玩家网格元素');
            }
            
            grid.innerHTML = '';
            
            if (!players || players.length === 0) {
                grid.innerHTML = '<div class="no-players">等待游戏开始...</div>';
                return;
            }
            
            players.forEach(player => {
                this.players.set(player.name, player);
                this.createPlayerCard(player);
            });
        } catch (error) {
            console.error('初始化玩家失败:', error);
            this.addLogEntry('error', `初始化玩家失败: ${error.message}`);
        }
    }

    createPlayerCard(player) {
        try {
            const grid = document.getElementById('players-grid');
            if (!grid) {
                throw new Error('找不到玩家网格元素');
            }
            
            const card = document.createElement('div');
            card.className = `player-card ${player.alive ? 'alive' : 'dead'}`;
            card.id = `player-${player.name}`;
            
            const roleIcon = this.getRoleIcon(player.role);
            const roleColor = this.getRoleColor(player.role);
            
            card.innerHTML = `
                <div class="player-icon" style="color: ${roleColor}">${roleIcon}</div>
                <div class="player-name">${player.name}</div>
                <div class="player-role" style="color: ${roleColor}">${this.getRoleName(player.role)}</div>
                <div class="player-info">
                    <span class="player-status ${player.alive ? 'alive' : 'dead'}">
                        ${player.alive ? '存活' : '死亡'}
                    </span>
                    ${player.speaking ? '<span class="player-speaking">发言中</span>' : ''}
                </div>
            `;
            
            grid.appendChild(card);
        } catch (error) {
            console.error('创建玩家卡片失败:', error);
            this.addLogEntry('error', `创建玩家卡片失败: ${error.message}`);
        }
    }

    updatePlayerStatus(data) {
        try {
            const card = document.getElementById(`player-${data.player}`);
            if (card) {
                // 更新基本状态
                card.className = `player-card ${data.alive ? 'alive' : 'dead'} ${data.speaking ? 'speaking' : ''}`;
                
                // 更新状态文本
                const statusSpan = card.querySelector('.player-status');
                if (statusSpan) {
                    statusSpan.className = `player-status ${data.alive ? 'alive' : 'dead'}`;
                    statusSpan.textContent = data.alive ? '存活' : '死亡';
                }
                
                // 更新发言状态
                const playerInfo = card.querySelector('.player-info');
                if (playerInfo) {
                    const speakingSpan = playerInfo.querySelector('.player-speaking');
                    if (data.speaking) {
                        if (!speakingSpan) {
                            const newSpeakingSpan = document.createElement('span');
                            newSpeakingSpan.className = 'player-speaking';
                            newSpeakingSpan.textContent = '发言中';
                            playerInfo.appendChild(newSpeakingSpan);
                        }
                    } else if (speakingSpan) {
                        speakingSpan.remove();
                    }
                }
            } else {
                console.warn(`找不到玩家 ${data.player} 的卡片`);
            }
        } catch (error) {
            console.error('更新玩家状态失败:', error);
            this.addLogEntry('error', `更新玩家状态失败: ${error.message}`);
        }
    }

    addLogEntry(type, message) {
        try {
            const log = document.getElementById('game-log');
            if (!log) {
                throw new Error('找不到游戏日志元素');
            }
            
            const entry = document.createElement('div');
            entry.className = `log-entry log-${type}`;
            
            const timestamp = new Date().toLocaleTimeString('zh-CN', { 
                hour12: false,
                hour: '2-digit',
                minute: '2-digit',
                second: '2-digit'
            });
            
            entry.innerHTML = `<span class="log-timestamp">[${timestamp}]</span>${message}`;
            log.appendChild(entry);
            log.scrollTop = log.scrollHeight;
        } catch (error) {
            console.error('添加日志条目失败:', error);
            // 这里不能再调用addLogEntry，否则会导致无限递归
            console.error(`日志内容: [${type}] ${message}`);
        }
    }

    getRoleName(role) {
        const roles = {
            'werewolf': '狼人',
            'villager': '村民',
            'seer': '预言家',
            'witch': '女巫',
            'hunter': '猎人'
        };
        return roles[role] || role;
    }
    
    getRoleIcon(role) {
        const icons = {
            'werewolf': '🐺',
            'villager': '👤',
            'seer': '🔮',
            'witch': '🧙‍♀️',
            'hunter': '🏹'
        };
        return icons[role] || '❓';
    }
    
    getRoleColor(role) {
        const colors = {
            'werewolf': '#ff4757',
            'villager': '#74b9ff',
            'seer': '#00b894',
            'witch': '#a29bfe',
            'hunter': '#fdcb6e'
        };
        return colors[role] || '#95a5a6';
    }

    updateConnectionStatus(connected) {
        const status = document.getElementById('connection-status');
        status.textContent = connected ? '已连接' : '未连接';
        status.className = connected ? 'connected' : 'disconnected';
    }

    setupEventListeners() {
        // 清空日志按钮
        document.getElementById('clear-log').addEventListener('click', () => {
            document.getElementById('game-log').innerHTML = '';
        });
        
        // 日志筛选功能
        const filterButtons = document.querySelectorAll('.filter-button');
        filterButtons.forEach(button => {
            button.addEventListener('click', () => {
                // 更新按钮状态
                filterButtons.forEach(btn => btn.classList.remove('active'));
                button.classList.add('active');
                
                // 筛选日志
                const filter = button.getAttribute('data-filter');
                const logEntries = document.querySelectorAll('.log-entry');
                
                logEntries.forEach(entry => {
                    if (filter === 'all' || entry.classList.contains(`log-${filter}`)) {
                        entry.style.display = 'block';
                    } else {
                        entry.style.display = 'none';
                    }
                });
            });
        });
    }
}

document.addEventListener('DOMContentLoaded', () => {
    // 隐藏加载界面
    setTimeout(() => {
        const loadingOverlay = document.getElementById('loading-overlay');
        if (loadingOverlay) {
            loadingOverlay.classList.add('hidden');
        }
    }, 1000);
    
    // 欢迎界面交互
    const startWatchingBtn = document.getElementById('start-watching');
    const welcomeOverlay = document.getElementById('welcome-overlay');
    
    if (startWatchingBtn && welcomeOverlay) {
        startWatchingBtn.addEventListener('click', () => {
            welcomeOverlay.classList.add('hidden');
        });
    }
    
    new GameClient();
});
