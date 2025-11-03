import React, { useState, useEffect } from 'react';
import apiClient from '../service/api'; 
import '../App.css';

function Wishlist() {
  const [newUrl, setNewUrl] = useState('');
  const [items, setItems] = useState([]);
  const [error, setError] = useState(''); 

  useEffect(() => {
    const fetchItems = async () => {
      const token = localStorage.getItem('token');
      if (!token) {
          setError('Please log in to see your wishlist.');
          return; 
      }
      
      try {
        const response = await apiClient.get('/wishlist');
        setItems(response.data);
        setError(''); 
      } catch (error) {
        // --- ADDED DETAILED LOGGING ---
        console.error("Detailed Fetch Error:", error.response || error.message || error); 
        // -----------------------------
        
        if (error.response && (error.response.status === 401 || error.response.status === 403)) {
             setError('Your session might have expired. Please log in again.');
             localStorage.removeItem('token'); 
        } else {
             setError('Could not fetch wishlist items.'); 
        }
      }
    };
    fetchItems();
  }, []); 

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!newUrl) return;
    try {
      const payload = { url: newUrl };
      const response = await apiClient.post('/wishlist', payload);
      setItems([...items, response.data]);
      setNewUrl('');
      setError('');
    } catch (error) {
      console.error("Error adding item:", error.response || error.message || error); // Added detail here too
      setError('Could not add item. Please try again.');
    }
  };

  const handleDelete = async (idToDelete) => {
    try {
      await apiClient.delete(`/wishlist/${idToDelete}`);
      setItems(items.filter(item => item.id !== idToDelete));
    } catch (error) {
      console.error("Error deleting item:", error.response || error.message || error); // Added detail here too
    }
  };

  const handleMarkAsPurchased = async (idToUpdate) => {
    try {
      const response = await apiClient.put(`/wishlist/${idToUpdate}/purchase`);
      setItems(items.map(item => 
        item.id === idToUpdate ? response.data : item 
      ));
    } catch (error) {
      console.error("Error updating item:", error.response || error.message || error); // Added detail here too
    }
  };

  if (error) {
    return (
        <div className="wishlist-container">
            <h2 className="error-message">{error}</h2>
        </div>
    )
  }

  return (
    <div className="wishlist-container">
      {/* ... rest of the JSX ... */}
      <form className="add-form" onSubmit={handleSubmit}>
        <label htmlFor="url-input">Product URL</label>
        <div className="input-group">
          <input
            type="text"
            id="url-input"
            value={newUrl}
            onChange={(e) => setNewUrl(e.target.value)}
            placeholder="https"
          />
          <button type="submit">Add</button>
        </div>
      </form>

      <h2>Items on your list</h2>
      <ul className="item-list">
        {items.map(item => (
          <li
            key={item.id}
            className={`list-item ${item.purchased ? 'purchased' : ''}`}
          >
            <div className="item-info">
              <span>🔗</span>
              <a href={item.itemUrl} target="_blank" rel="noopener noreferrer">
                {item.itemTitle}
              </a>
            </div>
            <div className="item-actions">
              <button
                className="action-btn delete-btn"
                onClick={() => handleDelete(item.id)}
              >
                🗑️
              </button>
              <button
                className="action-btn purchase-btn"
                onClick={() => handleMarkAsPurchased(item.id)}
              >
                ✔️
              </button>
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}

export default Wishlist;