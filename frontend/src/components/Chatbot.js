import React, { useState } from 'react';
import api from '../services/api';

/**
 * Simple chat UI that talks to the protected /api/chatbot/ask endpoint.
 */
function Chatbot() {
  const [messages, setMessages] = useState([
    {
      sender: 'bot',
      text: 'Hi! I am the E-Complaint Box assistant. I can help you with submitting complaints, tracking status, and understanding roles of Students, HODs, and the Principal.',
    },
  ]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSend = async (e) => {
    e.preventDefault();

    const trimmed = input.trim();
    if (!trimmed || loading) {
      return;
    }

    // Add user message to chat history
    const newMessages = [
      ...messages,
      { sender: 'user', text: trimmed },
    ];
    setMessages(newMessages);
    setInput('');
    setError('');
    setLoading(true);

    try {
      const response = await api.post('/chatbot/ask', { message: trimmed });
      const replyText = response.data?.data || 'Sorry, I could not generate a response.';

      setMessages((prev) => [
        ...prev,
        { sender: 'bot', text: replyText },
      ]);
    } catch (err) {
      console.error('Error calling chatbot API:', err);
      const apiMessage = err.response?.data?.message;
      setError(apiMessage || 'Failed to contact chatbot. Please try again.');
      setMessages((prev) => [
        ...prev,
        {
          sender: 'bot',
          text: 'Sorry, I had trouble answering that. Please try again in a moment.',
        },
      ]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container" style={{ maxWidth: '800px' }}>
      <div className="card mt-4">
        <div className="card-header d-flex justify-content-between align-items-center">
          <h3 className="mb-0">E-Complaint Box Chatbot</h3>
          <small className="text-muted">
            Ask about using the E-Complaint Box system.
          </small>
        </div>

        <div
          className="card-body"
          style={{
            height: '420px',
            display: 'flex',
            flexDirection: 'column',
          }}
        >
          <div
            className="mb-3"
            style={{
              flex: 1,
              overflowY: 'auto',
              border: '1px solid #e0e0e0',
              borderRadius: '4px',
              padding: '10px',
              backgroundColor: '#fafafa',
            }}
          >
            {messages.map((msg, index) => (
              <div
                key={index}
                className={`mb-2 d-flex ${
                  msg.sender === 'user' ? 'justify-content-end' : 'justify-content-start'
                }`}
              >
                <div
                  className={
                    msg.sender === 'user'
                      ? 'p-2 px-3 rounded bg-primary text-white'
                      : 'p-2 px-3 rounded bg-light border'
                  }
                  style={{ maxWidth: '80%' }}
                >
                  {msg.text}
                </div>
              </div>
            ))}
            {loading && (
              <div className="text-muted small mt-2">Chatbot is typing...</div>
            )}
          </div>

          {error && (
            <div className="alert alert-danger py-1 mb-2">{error}</div>
          )}

          <form onSubmit={handleSend} className="d-flex">
            <input
              type="text"
              className="form-control"
              placeholder="Type your question about the E-Complaint Box system..."
              value={input}
              onChange={(e) => setInput(e.target.value)}
              disabled={loading}
            />
            <button
              type="submit"
              className="btn btn-primary ml-2"
              style={{ marginLeft: '8px' }}
              disabled={loading || !input.trim()}
            >
              {loading ? 'Sending...' : 'Send'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}

export default Chatbot;


