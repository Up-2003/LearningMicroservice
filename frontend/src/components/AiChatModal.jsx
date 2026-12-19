import React, { useState, useRef, useEffect } from 'react';
import aiService from '../services/aiService';

const SKIN_TYPES = [
  { key: 'OILY', label: 'Oily Skin', icon: '✨' },
  { key: 'DRY', label: 'Dry Skin', icon: '💧' },
  { key: 'COMBINATION', label: 'Combination', icon: '⚖️' },
  { key: 'SENSITIVE', label: 'Sensitive', icon: '🌸' },
  { key: 'ACNE_PRONE', label: 'Acne-Prone', icon: '🛡️' },
  { key: 'NORMAL', label: 'Normal', icon: '🌿' }
];

const QUICK_PROMPTS = [
  { text: "Best AM & PM routine for oily, acne-prone skin", skinType: "OILY" },
  { text: "Deep hydration routine for dry and flaking skin", skinType: "DRY" },
  { text: "Long-lasting foundation and makeup tips for combination skin", skinType: "COMBINATION" },
  { text: "Gentle barrier repair routine for sensitive redness-prone skin", skinType: "SENSITIVE" }
];

export default function AiChatModal({ isOpen, onClose, onAddToCart, user }) {
  const [messages, setMessages] = useState([
    {
      id: 'welcome',
      sender: 'assistant',
      text: "👋 Hello! I am your AI Beauty & Skincare Advisor powered by Spring AI. Tell me about your skin type, concerns (e.g., acne, dry patches, hyperpigmentation), or makeup questions, and I'll tailor a clinical routine and recommend catalog products!",
      skinType: null,
      routineGuide: null,
      recommendedProducts: [],
      lifestyleTips: []
    }
  ]);
  const [inputMessage, setInputMessage] = useState('');
  const [selectedSkinType, setSelectedSkinType] = useState('COMBINATION');
  const [isLoading, setIsLoading] = useState(false);
  const [addedItemIds, setAddedItemIds] = useState({});
  const messagesEndRef = useRef(null);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    if (isOpen) {
      scrollToBottom();
    }
  }, [messages, isOpen]);

  const handleSendMessage = async (customText = null, customSkinType = null) => {
    const textToSend = (customText !== null ? customText : inputMessage).trim();
    if (!textToSend && !customSkinType) return;

    const currentSkin = customSkinType || selectedSkinType;
    const userMsg = {
      id: Date.now().toString(),
      sender: 'user',
      text: textToSend || `Please provide the curated skincare and makeup guide for ${currentSkin} skin.`
    };

    setMessages(prev => [...prev, userMsg]);
    if (customText === null) {
      setInputMessage('');
    }
    setIsLoading(true);

    try {
      const response = await aiService.consult({
        message: textToSend || `Curated routine for ${currentSkin}`,
        skinType: currentSkin,
        skinConcerns: [],
        makeupPreferences: []
      });

      if (response && response.data) {
        const aiData = response.data;
        const assistantMsg = {
          id: (Date.now() + 1).toString(),
          sender: 'assistant',
          text: aiData.reply,
          skinType: aiData.detectedSkinType,
          routineGuide: aiData.routineGuide,
          recommendedProducts: aiData.recommendedProducts || [],
          lifestyleTips: aiData.lifestyleTips || []
        };
        if (aiData.detectedSkinType) {
          setSelectedSkinType(aiData.detectedSkinType);
        }
        setMessages(prev => [...prev, assistantMsg]);
      } else {
        throw new Error('Invalid response from AI Service');
      }
    } catch (err) {
      console.error('AI Consultation error:', err);
      setMessages(prev => [
        ...prev,
        {
          id: (Date.now() + 1).toString(),
          sender: 'assistant',
          text: "⚠️ I couldn't reach the AI Advisor service right now. Please verify that `ai-service` (Port 8087) and `api-gateway` (Port 8080) are running.",
          error: true
        }
      ]);
    } finally {
      setIsLoading(false);
    }
  };

  const handleSelectSkinType = (skinKey) => {
    setSelectedSkinType(skinKey);
    handleSendMessage(`What is the recommended AM/PM routine, makeup tips, and products for ${skinKey} skin?`, skinKey);
  };

  const handleProductAdd = (product) => {
    if (onAddToCart) {
      onAddToCart({
        id: product.id,
        name: product.name,
        price: product.price,
        imageUrl: product.imageUrl
      });
      setAddedItemIds(prev => ({ ...prev, [product.id]: true }));
      setTimeout(() => {
        setAddedItemIds(prev => ({ ...prev, [product.id]: false }));
      }, 2500);
    }
  };

  const handleClearChat = () => {
    setMessages([
      {
        id: 'welcome',
        sender: 'assistant',
        text: "👋 Chat reset! Tell me your skin type or beauty question, and I'll find the best personalized advice for you.",
        skinType: null,
        routineGuide: null,
        recommendedProducts: [],
        lifestyleTips: []
      }
    ]);
  };

  if (!isOpen) return null;

  return (
    <div className="ai-modal-overlay" onClick={onClose}>
      <div className="ai-modal-container" onClick={(e) => e.stopPropagation()}>
        {/* Header */}
        <div className="ai-modal-header">
          <div className="ai-header-info">
            <div className="ai-avatar-badge">✨</div>
            <div>
              <h3>AI Beauty & Skincare Advisor</h3>
              <p className="ai-subtitle">
                Powered by <strong>Spring AI</strong> • Dermatological Routines & Makeup
              </p>
            </div>
          </div>
          <div className="ai-header-actions">
            <button
              className="ai-btn-icon"
              title="Clear Conversation"
              onClick={handleClearChat}
            >
              🔄
            </button>
            <button className="ai-btn-close" onClick={onClose} title="Close">
              ✕
            </button>
          </div>
        </div>

        {/* Skin Type Quick Selector Bar */}
        <div className="ai-skintype-bar">
          <span className="ai-skintype-label">Select Skin Type:</span>
          <div className="ai-skintype-chips">
            {SKIN_TYPES.map(type => (
              <button
                key={type.key}
                className={`ai-chip ${selectedSkinType === type.key ? 'active' : ''}`}
                onClick={() => handleSelectSkinType(type.key)}
              >
                <span>{type.icon}</span> {type.label}
              </button>
            ))}
          </div>
        </div>

        {/* Chat Feed */}
        <div className="ai-chat-feed">
          {messages.map((msg) => (
            <div
              key={msg.id}
              className={`ai-chat-bubble-row ${msg.sender === 'user' ? 'user' : 'assistant'}`}
            >
              {msg.sender === 'assistant' && (
                <div className="ai-avatar-sm">✨</div>
              )}
              <div className={`ai-bubble ${msg.sender} ${msg.error ? 'error' : ''}`}>
                <div className="ai-bubble-text">{msg.text}</div>

                {/* Skin Type Badge if detected */}
                {msg.skinType && (
                  <div className="ai-detected-type">
                    Target Skin Type: <strong>{msg.skinType}</strong>
                  </div>
                )}

                {/* AM/PM Routine and Makeup Guide */}
                {msg.routineGuide && (
                  <div className="ai-guide-card">
                    {msg.routineGuide.morningRoutine?.length > 0 && (
                      <div className="ai-guide-section">
                        <h4>☀️ Morning Routine (AM)</h4>
                        <ul>
                          {msg.routineGuide.morningRoutine.map((step, idx) => (
                            <li key={idx}>{step}</li>
                          ))}
                        </ul>
                      </div>
                    )}

                    {msg.routineGuide.eveningRoutine?.length > 0 && (
                      <div className="ai-guide-section">
                        <h4>🌙 Evening Routine (PM)</h4>
                        <ul>
                          {msg.routineGuide.eveningRoutine.map((step, idx) => (
                            <li key={idx}>{step}</li>
                          ))}
                        </ul>
                      </div>
                    )}

                    {msg.routineGuide.makeupTips?.length > 0 && (
                      <div className="ai-guide-section makeup">
                        <h4>💄 Non-Comedogenic Makeup Advice</h4>
                        <ul>
                          {msg.routineGuide.makeupTips.map((tip, idx) => (
                            <li key={idx}>{tip}</li>
                          ))}
                        </ul>
                      </div>
                    )}
                  </div>
                )}

                {/* Lifestyle & Ingredient Tips */}
                {msg.lifestyleTips?.length > 0 && (
                  <div className="ai-lifestyle-box">
                    <h5>💡 Dermatologist Best Practices:</h5>
                    <ul>
                      {msg.lifestyleTips.map((tip, idx) => (
                        <li key={idx}>{tip}</li>
                      ))}
                    </ul>
                  </div>
                )}

                {/* Recommended Products Carousel / List */}
                {msg.recommendedProducts?.length > 0 && (
                  <div className="ai-recommendations-block">
                    <h5>🛍️ Recommended Products for Your Routine:</h5>
                    <div className="ai-product-grid">
                      {msg.recommendedProducts.map((prod) => (
                        <div key={prod.id || prod.name} className="ai-product-item">
                          {prod.imageUrl && (
                            <img
                              src={prod.imageUrl}
                              alt={prod.name}
                              className="ai-prod-thumb"
                              onError={(e) => {
                                e.target.onerror = null;
                                e.target.src = 'https://images.unsplash.com/photo-1556228720-195a672e8a03?w=300&auto=format&fit=crop&q=60';
                              }}
                            />
                          )}
                          <div className="ai-prod-details">
                            {prod.applicationStep && (
                              <span className="ai-step-badge">{prod.applicationStep}</span>
                            )}
                            <h6 className="ai-prod-name">{prod.name}</h6>
                            <p className="ai-prod-why">{prod.whyRecommended}</p>
                            <div className="ai-prod-footer">
                              <span className="ai-prod-price">${Number(prod.price).toFixed(2)}</span>
                              <button
                                className={`ai-btn-add ${addedItemIds[prod.id] ? 'added' : ''}`}
                                onClick={() => handleProductAdd(prod)}
                                disabled={addedItemIds[prod.id]}
                              >
                                {addedItemIds[prod.id] ? '✓ Added' : '+ Add to Cart'}
                              </button>
                            </div>
                          </div>
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            </div>
          ))}

          {/* Typing Indicator */}
          {isLoading && (
            <div className="ai-chat-bubble-row assistant">
              <div className="ai-avatar-sm">✨</div>
              <div className="ai-bubble assistant ai-loading-bubble">
                <span className="ai-dot"></span>
                <span className="ai-dot"></span>
                <span className="ai-dot"></span>
                <span style={{ marginLeft: 8, fontSize: '0.85rem', color: '#666' }}>
                  Consulting Spring AI specialist...
                </span>
              </div>
            </div>
          )}

          <div ref={messagesEndRef} />
        </div>

        {/* Quick Prompts */}
        {messages.length <= 2 && (
          <div className="ai-quick-prompts">
            {QUICK_PROMPTS.map((qp, index) => (
              <button
                key={index}
                className="ai-quick-btn"
                onClick={() => {
                  setSelectedSkinType(qp.skinType);
                  handleSendMessage(qp.text, qp.skinType);
                }}
              >
                💬 {qp.text}
              </button>
            ))}
          </div>
        )}

        {/* Chat Input Bar */}
        <form
          className="ai-chat-input-area"
          onSubmit={(e) => {
            e.preventDefault();
            handleSendMessage();
          }}
        >
          <input
            type="text"
            className="ai-input-field"
            placeholder="Describe your skin concerns, routine goals, or makeup question..."
            value={inputMessage}
            onChange={(e) => setInputMessage(e.target.value)}
            disabled={isLoading}
          />
          <button
            type="submit"
            className="ai-send-btn"
            disabled={isLoading || !inputMessage.trim()}
          >
            Send ➔
          </button>
        </form>
      </div>
    </div>
  );
}
