import { IResponsePayload, Payload, PostApi } from "../AuthWrapper";
import { IAddContactAddressReq, IDeleteContactAddressReq, IContactsAddressData, IUpdateContactAddressReq, IContactsTo } from "../Payload";


async function Add(payload: IAddContactAddressReq): Promise<IResponsePayload<IContactsAddressData[]>> {
    return await PostApi("contact/address/add", Payload(payload))
}

async function Update(payload: IUpdateContactAddressReq): Promise<IResponsePayload<IContactsAddressData[]>> {
    return await PostApi("contact/address/update", Payload(payload))
}

async function Delete(payload: IDeleteContactAddressReq): Promise<IResponsePayload<IContactsAddressData[]>> {
    return await PostApi("contact/address/delete", Payload(payload))
}

async function Get(payload: object): Promise<IResponsePayload<IContactsAddressData[]>> {
    return await PostApi("contact/address/get/all", Payload(payload))
}


export const ContactAddressActions = {
    Add: Add,
    Get: Get,
    Update: Update,
    Delete: Delete
}