const launcher = document.getElementById('chat-launcher');
const windowDiv = document.getElementById('chat-window');
const messagesContainer = document.getElementById('chat-messages');
const userInput = document.getElementById('user-input');
const sendBtn = document.getElementById('send-btn');
const voiceBtn = document.getElementById('voice-btn');
const typingIndicator = document.getElementById('typing-indicator');
const voiceIndicator = document.getElementById('voice-indicator');

let isChatOpen = false;

function toggleChat() {
    isChatOpen = !isChatOpen;
    if (isChatOpen) {
        windowDiv.classList.remove('hidden');
        windowDiv.classList.add('flex');
    } else {
        windowDiv.classList.add('hidden');
        windowDiv.classList.remove('flex');
    }
}

launcher.addEventListener('click', toggleChat);

// Reconnaissance Vocale - Multilingue avec affichage en temps réel
const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
if (SpeechRecognition) {
    const recognition = new SpeechRecognition();
    recognition.continuous = false;
    recognition.interimResults = true; // Afficher le texte en temps réel
    // Pas de lang défini = détection automatique de la langue du navigateur

    recognition.onstart = () => {
        voiceIndicator.classList.remove('hidden');
        voiceBtn.classList.add('text-rose-500', 'bg-rose-50');
        userInput.placeholder = "🎙️ Je vous écoute...";
    };

    recognition.onresult = (event) => {
        let transcript = '';
        for (let i = event.resultIndex; i < event.results.length; i++) {
            transcript += event.results[i][0].transcript;
        }
        // Afficher le texte transcrit dans le champ de saisie
        userInput.value = transcript;
        
        // Si c'est le résultat final, afficher comme message utilisateur
        if (event.results[event.results.length - 1].isFinal) {
            addMessage(transcript, 'user');
            userInput.value = '';
            // Envoyer automatiquement après la fin de la parole
            sendMessageFromVoice(transcript);
        }
    };

    recognition.onend = () => {
        voiceIndicator.classList.add('hidden');
        voiceBtn.classList.remove('text-rose-500', 'bg-rose-50');
        userInput.placeholder = "Écrivez votre message...";
    };

    recognition.onerror = (event) => {
        console.log("Erreur reconnaissance vocale:", event.error);
        voiceIndicator.classList.add('hidden');
        voiceBtn.classList.remove('text-rose-500', 'bg-rose-50');
        userInput.placeholder = "Écrivez votre message...";
    };

    voiceBtn.addEventListener('click', () => {
        recognition.start();
    });
} else {
    voiceBtn.style.display = 'none';
    console.log("Speech recognition not supported");
}

// Fonction séparée pour envoi vocal (évite double affichage)
async function sendMessageFromVoice(text) {
    if (!text.trim()) return;

    typingIndicator.classList.remove('hidden');
    messagesContainer.scrollTop = messagesContainer.scrollHeight;

    try {
        const response = await fetch('http://localhost:7070/chat', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ message: text })
        });

        const data = await response.json();
        addMessage(data.response, 'ai');
    } catch (error) {
        addMessage("Désolé, une erreur est survenue lors de la connexion au serveur.", 'ai');
    } finally {
        typingIndicator.classList.add('hidden');
        messagesContainer.scrollTop = messagesContainer.scrollHeight;
    }
}

async function sendMessage() {
    const text = userInput.value.trim();
    if (!text) return;

    addMessage(text, 'user');
    userInput.value = '';

    typingIndicator.classList.remove('hidden');
    messagesContainer.scrollTop = messagesContainer.scrollHeight;

    try {
        const response = await fetch('http://localhost:7070/chat', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ message: text })
        });

        const data = await response.json();
        addMessage(data.response, 'ai');
    } catch (error) {
        addMessage("Désolé, une erreur est survenue lors de la connexion au serveur.", 'ai');
    } finally {
        typingIndicator.classList.add('hidden');
        messagesContainer.scrollTop = messagesContainer.scrollHeight;
    }
}

function addMessage(text, type) {
    const wrapper = document.createElement('div');
    wrapper.className = 'flex flex-col gap-1 anim-fade-in translate-y-0 opacity-100 transition-all duration-300';
    
    if (type === 'user') {
        wrapper.innerHTML = `
            <div class="bg-indigo-600 text-white px-4 py-3 rounded-2xl rounded-br-sm shadow-md max-w-[85%] text-sm leading-relaxed self-end">
                ${text}
            </div>
            <span class="text-[10px] text-slate-400 font-medium self-end mr-1">Vous • À l'instant</span>
        `;
    } else {
        wrapper.innerHTML = `
            <div class="bg-white border border-slate-100 text-slate-700 px-4 py-3 rounded-2xl rounded-bl-sm shadow-sm max-w-[85%] text-sm leading-relaxed self-start">
                ${text}
            </div>
            <span class="text-[10px] text-slate-400 font-medium self-start ml-1">IA • À l'instant</span>
        `;
    }
    
    messagesContainer.appendChild(wrapper);
    messagesContainer.scrollTop = messagesContainer.scrollHeight;
}

sendBtn.addEventListener('click', sendMessage);
userInput.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') sendMessage();
});
