import { IResponsePayload, Payload, PostApi } from "../AuthWrapper";
import { IAddContactEmailReq, IContactEmailData, IDeleteContactEmailReq, IUpdateContactEmailReq } from "../Payload";


async function Add(payload: IAddContactEmailReq): Promise<IResponsePayload<IContactEmailData[]>> {
    return await PostApi("contact/email/add", Payload(payload))
}

async function Update(payload: IUpdateContactEmailReq): Promise<IResponsePayload<IContactEmailData[]>> {
    return await PostApi("contact/email/update", Payload(payload))
}

async function Delete(payload: IDeleteContactEmailReq): Promise<IResponsePayload<IContactEmailData[]>> {
    return await PostApi("contact/email/delete", Payload(payload))
}

async function Get(payload: object): Promise<IResponsePayload<IContactEmailData[]>> {
    return await PostApi("contact/email/get/all", Payload(payload))
}

export const ContactEmailActions = {
    Add: Add,
    Update: Update,
    Delete: Delete,
    Get: Get
}