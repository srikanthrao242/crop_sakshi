import React, { useEffect, useState } from 'react';
import { Box, Container, Button } from '@mui/material';
import { IProposal, ProposalActions } from '../../api/actions/ProposalsActions';
import ProposalDetails from './ProposalDetails';
import ProposalList from './ProposalList';
import ProposalForm from './ProposalForm';
import { useScheduler } from '../../context/SchedulerContext';

type ViewMode = 'list' | 'details' | 'add' | 'edit';

interface IProposalComponentProp {
  meetingId: string;
}

const ProposalsComponent: React.FC<IProposalComponentProp> = ({ meetingId }) => {
  const [selectedProposal, setSelectedProposal] = useState<IProposal | null>(null);
  const [viewMode, setViewMode] = useState<ViewMode>('list');
  const [proposals, setProposals] = useState<IProposal[]>([])

  const scheduler = useScheduler();

  // Fetch proposals only once per meetingId change
  const fetchProposals = async () => {
    if (meetingId) {
      try {
        const res = await ProposalActions.GetProposals({ meetingId: meetingId });
        if (res?.payload) {
          setProposals(res.payload); // Update scheduler's proposals
        }
      } catch (err) {
        console.error('Failed to fetch proposals:', err);
      }
    }
  };
  useEffect(() => {
    fetchProposals()
  }, [meetingId]);

  const handleProposalSelect = (proposal: IProposal) => {
    setSelectedProposal(proposal);
    setViewMode('details');
  };

  const handleAddProposal = async (newProposal: IProposal) => {
    if (scheduler.editSchedulerContext?.id) {
      try {
        await ProposalActions.AddProposal({
          meetingId: scheduler.editSchedulerContext.id,
          title: newProposal.title || '',
          description: newProposal.description || '',
        });
        setViewMode('list');
        // Fetch updated proposals
        await ProposalActions.GetProposals({ meetingId: scheduler.editSchedulerContext.id }).then(
          (res) => {
            if (res?.payload) {
              setProposals(res.payload);
            }
          }
        );
      } catch (err) {
        console.error('Failed to add proposal:', err);
      }
    }
  };

  const handleEditProposal = async (updatedProposal: IProposal) => {
    if (scheduler.editSchedulerContext?.id && updatedProposal.id) {
      try {
        await ProposalActions.UpdateProposal({
          id: updatedProposal.id,
          meetingId: scheduler.editSchedulerContext.id,
          title: updatedProposal.title || '',
          description: updatedProposal.description || '',
        });
        setViewMode('details');
        // Fetch updated proposals
        await ProposalActions.GetProposals({ meetingId: scheduler.editSchedulerContext.id }).then(
          (res) => {
            if (res?.payload) {
              setProposals(res.payload);
            }
          }
        );
      } catch (err) {
        console.error('Failed to update proposal:', err);
      }
    }
  };

  const handleDeleteProposal = async (proposalId: string) => {
    try {
      setProposals(
        proposals.filter((proposal) => proposal.id !== proposalId)
      );
      setViewMode('list');
    } catch (err) {
      console.error('Failed to delete proposal:', err);
    }
  };

  return (
    <Container>
      <Box mb={2}>
        <Button variant="contained" onClick={() => setViewMode('add')}>
          Add Proposal
        </Button>
      </Box>
      <Box>
        {viewMode === 'list' && (
          <ProposalList
            proposals={proposals}
            onSelectProposal={handleProposalSelect}
          />
        )}
        {viewMode === 'details' && selectedProposal && (
          <ProposalDetails
            proposal={selectedProposal}
            onBack={() => setViewMode('list')}
            onEdit={() => setViewMode('edit')}
            onDelete={() => selectedProposal.id && handleDeleteProposal(selectedProposal.id)}
          />
        )}
        {viewMode === 'add' && (
          <ProposalForm onSubmit={handleAddProposal} onCancel={() => setViewMode('list')} />
        )}
        {viewMode === 'edit' && selectedProposal && (
          <ProposalForm
            proposal={selectedProposal}
            onSubmit={handleEditProposal}
            onCancel={() => setViewMode('details')}
          />
        )}
      </Box>
    </Container>
  );
}

export default ProposalsComponent;
