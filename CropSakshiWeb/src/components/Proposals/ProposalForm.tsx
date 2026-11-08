import React, { useState } from 'react';
import { Box, TextField, Button } from '@mui/material';
import { IProposal } from '../../api/actions/ProposalsActions';

interface ProposalFormProps {
  proposal?: IProposal;
  onSubmit: (proposal: IProposal) => void;
  onCancel: () => void;
}

const ProposalForm: React.FC<ProposalFormProps> = ({ proposal, onSubmit, onCancel }) => {
  const [title, setTitle] = useState(proposal?.title || '');
  const [description, setDescription] = useState(proposal?.description || '');

  const handleSubmit = (e: React.MouseEvent<HTMLButtonElement, MouseEvent>) => {
    //e.preventDefault()
    const newProposal: IProposal = {
      id: proposal?.id, // Generate ID for new proposal
      title,
      description,
      createdBy: '',
      createdByUserName: ''
    };
    onSubmit(newProposal);
  };

  return (
    <Box>
      <TextField
        label="Title"
        fullWidth
        value={title}
        onChange={(e) => setTitle(e.target.value)}
        margin="normal"
      />
      <TextField
        label="Description"
        fullWidth
        multiline
        rows={4}
        value={description}
        onChange={(e) => setDescription(e.target.value)}
        margin="normal"
      />
      <Box mt={2}>
        <Button variant="contained" onClick={e => handleSubmit(e)} sx={{ mr: 2 }}>
          {proposal ? 'Update Proposal' : 'Add Proposal'}
        </Button>
        <Button variant="outlined" onClick={onCancel}>
          Cancel
        </Button>
      </Box>
    </Box>
  );
};

export default ProposalForm;
