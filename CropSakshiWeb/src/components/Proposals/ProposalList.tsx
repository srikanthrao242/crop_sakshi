import React from 'react';
import { Box, List, ListItem, ListItemText, Button, Paper } from '@mui/material';
import { IProposal } from '../../api/actions/ProposalsActions';

interface ProposalListProps {
  proposals: IProposal[];
  onSelectProposal: (proposal: IProposal) => void;
}

const ProposalList: React.FC<ProposalListProps> = ({ proposals, onSelectProposal }) => {
  return (
    <Box>
      <List>
        {proposals && proposals.map((proposal) => (
          <ListItem key={proposal.id} component={Paper} sx={{ mb: 2, p: 2 }}>
            <ListItemText
              primary={proposal.title}
              secondary={`Created by: ${proposal.createdByUserName} - ${proposal.description}`}
            />
            <Button onClick={() => onSelectProposal(proposal)} variant="contained">
              View Details
            </Button>
          </ListItem>
        ))}
      </List>
    </Box>
  );
};

export default ProposalList;
