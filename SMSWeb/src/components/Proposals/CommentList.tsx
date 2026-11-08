import React, { useState } from 'react';
import { Box, Typography, List, ListItem, ListItemText, TextField, Button, IconButton } from '@mui/material';
import { Comment } from '../../api/actions/ProposalsActions';
import EditIcon from '@mui/icons-material/Edit';

interface CommentListProps {
  comments: Comment[];
  onAddComment: (content: string) => void;
  onEditComment: (commentId: string, updatedContent: string) => void;
}

const CommentList: React.FC<CommentListProps> = ({ comments, onAddComment, onEditComment }) => {
  const [newComment, setNewComment] = useState('');
  const [editingComment, setEditingComment] = useState<Comment | null>(null);
  const [editContent, setEditContent] = useState('');

  const handleAddComment = () => {
    if (newComment.trim()) {
      onAddComment(newComment);
      setNewComment('');
    }
  };

  const handleEditClick = (comment: Comment) => {
    if (comment.content) {
      setEditingComment(comment);
      setEditContent(comment.content);
    }
  };

  const handleSaveEdit = () => {
    if (editingComment && editingComment.id && editContent.trim()) {
      onEditComment(editingComment.id, editContent);
      setEditingComment(null);
      setEditContent('');
    }
  };

  return (
    <Box>
      <Typography variant="h6">Comments</Typography>
      <List>
        {comments.map((comment) => (
          <ListItem key={comment.id}>
            <ListItemText
              primary={
                editingComment?.id === comment.id ? (
                  <TextField
                    fullWidth
                    value={editContent}
                    onChange={(e) => setEditContent(e.target.value)}
                    onBlur={handleSaveEdit}
                  />
                ) : (
                  comment.content
                )
              }
              secondary={`By: ${comment.commentedUserName}`}
            />
            {editingComment?.id !== comment.id && (
              <IconButton onClick={() => handleEditClick(comment)}>
                <EditIcon />
              </IconButton>
            )}
          </ListItem>
        ))}
      </List>
      <TextField
        label="Add a Comment"
        fullWidth
        value={newComment}
        onChange={(e) => setNewComment(e.target.value)}
      />
      <Button onClick={handleAddComment} variant="contained" sx={{ mt: 1 }}>Add Comment</Button>
    </Box>
  );
};

export default CommentList;
