import React, { useEffect, useState } from 'react';
import { notificationService } from '../services/notificationService';

export default function NotificationModal({ isOpen, onClose, user, onUpdateCount }) {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (isOpen && user?.userId) {
      loadNotifications();
    }
  }, [isOpen, user]);

  const loadNotifications = async () => {
    setLoading(true);
    try {
      const data = await notificationService.getUserNotifications(user.userId);
      setNotifications(data || []);
      if (onUpdateCount) onUpdateCount();
    } catch (err) {
      console.error('Failed to load notifications', err);
    } finally {
      setLoading(false);
    }
  };

  const handleMarkAsRead = async (id) => {
    try {
      await notificationService.markAsRead(id);
      setNotifications((prev) =>
        prev.map((n) => (n.id === id ? { ...n, read: true } : n))
      );
      if (onUpdateCount) onUpdateCount();
    } catch (err) {
      console.error('Failed to mark as read', err);
    }
  };

  const handleMarkAllRead = async () => {
    try {
      await notificationService.markAllAsRead(user.userId);
      setNotifications((prev) => prev.map((n) => ({ ...n, read: true })));
      if (onUpdateCount) onUpdateCount();
    } catch (err) {
      console.error('Failed to mark all as read', err);
    }
  };

  if (!isOpen) return null;

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content notification-modal-content" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2>Notifications ({notifications.filter((n) => !n.read).length} unread)</h2>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            {notifications.some((n) => !n.read) && (
              <button className="mark-all-btn" onClick={handleMarkAllRead}>
                Mark all as read
              </button>
            )}
            <button className="modal-close-btn" onClick={onClose}>✕</button>
          </div>
        </div>

        <div className="notifications-body">
          {loading ? (
            <div className="loading-state">Loading notifications...</div>
          ) : !user ? (
            <div className="empty-state">Please sign in to view notifications.</div>
          ) : notifications.length === 0 ? (
            <div className="empty-state">
              <span style={{ fontSize: '2.5rem' }}>🔔</span>
              <h3>No notifications yet</h3>
              <p>You'll receive updates here when you place orders or receive deals.</p>
            </div>
          ) : (
            <div className="notifications-list">
              {notifications.map((item) => (
                <div
                  key={item.id}
                  className={`notification-item ${item.read ? 'read' : 'unread'}`}
                  onClick={() => !item.read && handleMarkAsRead(item.id)}
                >
                  <div className="notification-icon">
                    {item.type === 'ORDER_CONFIRMED' || item.type === 'ORDER_PLACED' ? '📦' : '🔔'}
                  </div>

                  <div className="notification-content">
                    <div className="notification-title-row">
                      <h4>{item.title}</h4>
                      <span className="notification-time">
                        {new Date(item.createdAt).toLocaleDateString()} {new Date(item.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                      </span>
                    </div>

                    <p className="notification-msg">{item.message}</p>

                    <div className="notification-meta-row">
                      <span className="channel-tag">{item.channel}</span>
                      {!item.read && <span className="unread-dot">● New</span>}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
