let stompClient = null;
let currentCustomerId = null;

document.addEventListener("DOMContentLoaded", function() {
    const customerIdElement = document.getElementById('chatCustomerId');
    if (!customerIdElement) return; // Not logged in or element missing
    
    currentCustomerId = customerIdElement.value;
    
    // Connect automatically if logged in
    connect();

    const chatWidgetBtn = document.getElementById('chatWidgetBtn');
    const chatWidgetBox = document.getElementById('chatWidgetBox');
    const closeChatBtn = document.getElementById('closeChatBtn');
    const sendChatBtn = document.getElementById('sendChatBtn');
    const chatInput = document.getElementById('chatInput');

    // Toggle Chat Box
    if (chatWidgetBtn) {
        chatWidgetBtn.addEventListener('click', function() {
            chatWidgetBox.style.display = chatWidgetBox.style.display === 'none' || chatWidgetBox.style.display === '' ? 'flex' : 'none';
            if (chatWidgetBox.style.display === 'flex') {
                loadChatHistory();
                scrollToBottom();
            }
        });
    }

    if (closeChatBtn) {
        closeChatBtn.addEventListener('click', function() {
            chatWidgetBox.style.display = 'none';
        });
    }

    // Send Message
    if (sendChatBtn) {
        sendChatBtn.addEventListener('click', sendMessage);
    }

    if (chatInput) {
        chatInput.addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                sendMessage();
            }
        });
    }
    
    // Bind to the "Chat với lễ tân" button in room detail if it exists
    const roomDetailChatBtn = document.getElementById('openChatRoomDetailBtn');
    if (roomDetailChatBtn) {
        roomDetailChatBtn.addEventListener('click', function(e) {
            e.preventDefault();
            if(chatWidgetBox) {
                chatWidgetBox.style.display = 'flex';
                loadChatHistory();
                scrollToBottom();
            } else {
                alert("Vui lòng đăng nhập để chat với lễ tân!");
            }
        });
    }
});

let isHistoryLoaded = false;
function loadChatHistory() {
    if (isHistoryLoaded || !currentCustomerId) return;
    
    fetch(`/api/chat/history/${currentCustomerId}`)
        .then(response => response.json())
        .then(data => {
            const messagesArea = document.getElementById('chatMessagesArea');
            if (messagesArea) {
                messagesArea.innerHTML = ''; // clear existing
                data.forEach(msg => showMessage(msg));
                scrollToBottom();
                isHistoryLoaded = true;
            }
        })
        .catch(err => console.error("Could not load chat history", err));
}

function connect() {
    const socket = new SockJS('/ws-hotel');
    stompClient = Stomp.over(socket);
    stompClient.debug = null; // Disable debug logging
    
    stompClient.connect({}, function (frame) {
        console.log('Connected: ' + frame);
        // Subscribe to customer's personal queue
        stompClient.subscribe('/user/queue/messages', function (messageOutput) {
            showMessage(JSON.parse(messageOutput.body));
        });
    });
}

function sendMessage() {
    const chatInput = document.getElementById('chatInput');
    const content = chatInput.value.trim();
    if (content && stompClient) {
        const chatMessage = {
            customerId: currentCustomerId,
            senderId: currentCustomerId,
            content: content
        };
        
        stompClient.send("/app/chat.sendMessage", {}, JSON.stringify(chatMessage));
        chatInput.value = '';
    }
}

function showMessage(message) {
    const messagesArea = document.getElementById('chatMessagesArea');
    if (!messagesArea) return;
    
    const isMine = message.senderId === currentCustomerId;
    const msgElement = document.createElement('div');
    msgElement.classList.add('chat-msg');
    msgElement.classList.add(isMine ? 'msg-mine' : 'msg-admin');
    
    const bubble = document.createElement('div');
    bubble.classList.add('msg-bubble');
    bubble.textContent = message.content;
    
    const timeSpan = document.createElement('div');
    timeSpan.classList.add('msg-time');
    const d = new Date(message.timestamp || Date.now());
    timeSpan.textContent = d.getHours().toString().padStart(2, '0') + ':' + d.getMinutes().toString().padStart(2, '0');
    
    msgElement.appendChild(bubble);
    msgElement.appendChild(timeSpan);
    
    messagesArea.appendChild(msgElement);
    scrollToBottom();
}

function scrollToBottom() {
    const messagesArea = document.getElementById('chatMessagesArea');
    if (messagesArea) {
        messagesArea.scrollTop = messagesArea.scrollHeight;
    }
}
