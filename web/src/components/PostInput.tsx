import { useState } from 'react';

const PostInput = ({ onSubmit }) => {
  const [content, setContent] = useState('');

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!content.trim()) return; // Prevent empty submissions
    onSubmit(content);
    setContent('');
  };

  return (
    <form onSubmit={handleSubmit}>
      <input 
        type="text" 
        value={content} 
        onChange={(e) => setContent(e.target.value)}
        placeholder="Write a post..."
      />
      <button type="submit">Post</button>
    </form>
  );
};

export default PostInput;
