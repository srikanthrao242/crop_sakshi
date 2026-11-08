import React, { useEffect, useState } from 'react';
import { Box, Typography, Divider, Button } from '@mui/material';
import { IProposal, Comment, ProposalActions } from '../../api/actions/ProposalsActions';
import RatingComponent from './RatingComponent';
import CommentList from './CommentList';
import { useScheduler } from '../../context/SchedulerContext';
import { useAuth } from '../../context/AuthContext';

interface ProposalDetailsProps {
  proposal: IProposal;
  onBack: () => void;
  onEdit: () => void;
  onDelete: () => void;
}

const ProposalDetails: React.FC<ProposalDetailsProps> = ({ proposal, onBack, onEdit, onDelete }) => {

  const [comments, setComments] = useState<Comment[]>([])

  const getComments = () => {
    if (proposal?.id) {
      ProposalActions.GetComments({ proposalId: proposal.id }).then(res => {
        if (res?.payload) {
          setComments(res.payload)
        }
      })
    }
  }

  useEffect(() => {
    getComments()
  }, [proposal.id])

  const handleAddComment = (content: string) => {
    const newComment = {
      proposalId: proposal.id || "",
      content: content
    };
    ProposalActions.AddComment(newComment).then(res => {
      getComments()
    })
  };

  const handleEditComment = (commentId: string, updatedContent: string) => {
    ProposalActions.UpdateComment({ id: commentId, content: updatedContent }).then(res => {
      getComments()
    })
  };

  return (
    <Box>
      <Button variant="outlined" onClick={onBack}>Back</Button>
      <Typography variant="h4" gutterBottom>{proposal.title}</Typography>
      <Typography variant="body1">{proposal.description}</Typography>
      <Divider sx={{ my: 2 }} />
      <RatingComponent proposal={proposal} />
      <CommentList
        comments={comments}
        onAddComment={handleAddComment}
        onEditComment={handleEditComment}
      />
      <Box mt={2}>
        <Button variant="contained" onClick={onEdit} sx={{ mr: 2 }}>
          Edit Proposal
        </Button>
        <Button variant="outlined" color="error" onClick={onDelete}>
          Delete Proposal
        </Button>
      </Box>
    </Box>
  );
};

export default ProposalDetails;
