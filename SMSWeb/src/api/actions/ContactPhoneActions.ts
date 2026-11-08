import { IResponsePayload, Payload, PostApi } from "../AuthWrapper";
import { IAddContactPhoneReq, IUpdateContactPhoneReq, IDeleteContactPhoneReq, IContactPhoneData } from "../Payload";


async function Add(payload: IAddContactPhoneReq): Promise<IResponsePayload<IContactPhoneData[]>> {
    return await PostApi("contact/phone/add", Payload(payload))
}

async function Update(payload: IUpdateContactPhoneReq): Promise<IResponsePayload<IContactPhoneData[]>> {
    return await PostApi("contact/phone/update", Payload(payload))
}

async function Delete(payload: IDeleteContactPhoneReq): Promise<IResponsePayload<IContactPhoneData[]>> {
    return await PostApi("contact/phone/delete", Payload(payload))
}

async function Get(payload: object): Promise<IResponsePayload<IContactPhoneData[]>> {
    return await PostApi("contact/phone/get/all", Payload(payload))
}


export const ContactPhoneActions = {
    Add: Add,
    Update: Update,
    Delete: Delete,
    Get: Get
}