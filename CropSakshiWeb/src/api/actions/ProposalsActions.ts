import { IResponsePayload, PostApi, Payload } from "../AuthWrapper";

// src/types.ts
export interface Comment {
  id?: string;
  proposalId?: string;
  content?: string;
  commentedBy?: string;
  commentedUserName?: string;
}

export interface Rating {
  id?: string;
  proposalId?: string;
  score?: number;
  ratedBy?: string;
  ratedUserName?: string;
}

export interface IProposal {
  id?: string;
  meetingId?: string;
  title?: string;
  createdBy?: string;
  createdByUserName?: string;
  description?: string;
}


export interface Proposal {
  id?: string;
  title: string;
  createdBy: string;
  createdByUserName: string;
  description: string;
  comments: Comment[];
  ratings: Rating[];
}

export interface AddProposal {
  title: string;
  meetingId: string;
  description: string;
}

export interface UpdateProposal {
  id: string;
  title: string;
  meetingId: string;
  description: string;
}

export interface Meeting {
  id: string;
  title: string;
  proposal: Proposal[];
}



async function GetProposalDetails(payload: { meetingId: string }): Promise<IResponsePayload<Meeting>> {
  return await PostApi("proposal/all", Payload(payload))
}

async function GetProposals(payload: { meetingId: string }): Promise<IResponsePayload<IProposal[]>> {
  return await PostApi("proposal/get", Payload(payload))
}

async function AddProposal(payload: AddProposal): Promise<IResponsePayload<boolean>> {
  return await PostApi("proposal/add", Payload(payload))
}

async function UpdateProposal(payload: UpdateProposal): Promise<IResponsePayload<boolean>> {
  return await PostApi("proposal/update", Payload(payload))
}

async function DeleteProposal(payload: { id: string }): Promise<IResponsePayload<boolean>> {
  return await PostApi("proposal/delete", Payload(payload))
}


async function GetComments(payload: { proposalId: string }): Promise<IResponsePayload<Comment[]>> {
  return await PostApi("proposal/comments/get", Payload(payload))
}

async function AddComment(payload: { proposalId: string, content: string }): Promise<IResponsePayload<boolean>> {
  return await PostApi("proposal/comments/add", Payload(payload))
}

async function UpdateComment(payload: { id: string, content: string }): Promise<IResponsePayload<boolean>> {
  return await PostApi("proposal/comments/update", Payload(payload))
}

async function GetRatings(payload: { proposalId: string }): Promise<IResponsePayload<Rating[]>> {
  return await PostApi("proposal/ratings/get", Payload(payload))
}

async function AddRating(payload: { proposalId: string, score: number }): Promise<IResponsePayload<boolean>> {
  return await PostApi("proposal/ratings/add", Payload(payload))
}

async function UpdateRating(payload: { id: string, score: number }): Promise<IResponsePayload<boolean>> {
  return await PostApi("proposal/ratings/update", Payload(payload))
}

async function DeleteComment(payload: { id: string }): Promise<IResponsePayload<boolean>> {
  return await PostApi("proposal/comments/delete", Payload(payload))
}

export const ProposalActions = {
  GetProposalDetails: GetProposalDetails,
  AddProposal: AddProposal,
  UpdateProposal: UpdateProposal,
  DeleteProposal: DeleteProposal,
  AddComment: AddComment,
  UpdateComment: UpdateComment,
  GetProposals: GetProposals,
  GetComments: GetComments,
  GetRatings: GetRatings,
  AddRating: AddRating,
  UpdateRating: UpdateRating
}