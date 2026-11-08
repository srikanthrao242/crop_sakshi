import React, { useEffect, useState } from 'react';
import { Box, Typography, Rating, Button } from '@mui/material';
import { Rating as RatingType, IProposal, ProposalActions } from '../../api/actions/ProposalsActions';
import { useAuth } from '../../context/AuthContext';

interface RatingComponentProps {
  proposal: IProposal;
}

const RatingComponent: React.FC<RatingComponentProps> = ({ proposal }) => {
  const [userRating, setUserRating] = React.useState<number | null>(null);

  const [ratings, setRatings] = useState<RatingType[]>([])

  const [currentUserRating, setCurrentUserRating] = useState<RatingType | undefined>()

  const auth = useAuth()

  const getRatings = () => {
    if (proposal?.id) {
      ProposalActions.GetRatings({ proposalId: proposal.id }).then(res => {
        if (res?.payload) {
          setRatings(res.payload)
          const rating = ratings.find(v => v.ratedBy === auth?.loggedInUser?.userRoleId)
          setCurrentUserRating(rating)
        }
      })
    }
  }

  useEffect(() => {
    getRatings()
  }, [proposal.id])

  const handleRatingChange = (event: React.SyntheticEvent, value: number | null) => {
    if (value !== null) {
      setUserRating(value);
    }
  };

  const handleSaveRating = () => {
    if (userRating !== null) {
      if (currentUserRating && currentUserRating.id) {
        ProposalActions.UpdateRating({ id: currentUserRating.id, score: userRating }).then(res => {
          getRatings()
        })
      } else if (proposal?.id) {
        ProposalActions.AddRating({ proposalId: proposal.id, score: userRating }).then(res => {
          getRatings()
        })
      }
    }
  };

  const averageRating = ratings.length
    ? ratings.reduce((sum, rating) => sum + (rating.score || 0), 0) / ratings.length
    : 0;

  return (
    <Box>
      <Typography variant="h6">Rating</Typography>
      <Rating
        value={userRating ?? averageRating}
        onChange={handleRatingChange}
      />
      <Button onClick={handleSaveRating} variant="contained" sx={{ mt: 1 }}>
        {userRating !== null ? "Update Rating" : "Add Rating"}
      </Button>
    </Box>
  );
};

export default RatingComponent;
