import { FormProvider, useForm } from "react-hook-form";
import { FormInputFieldProps } from "../Form/FormInputField";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { TransactionActions } from "../../api/actions/TransactionActions";
import { Grid, Button } from "@mui/material";
import { useAuth } from "../../context/AuthContext";
import { useState } from "react";

import { useErrorContext } from "../../context/ErrorContext";
import { useSuccessContext } from "../../context/SuccessContext";
import { getRazorpayKey } from "../../config/Global";

interface PaymentFormProps {
    houseId?: string,
    billId?: string,
    totalBill?: number;
    pendingBill?: number;
    setAddPopup: React.Dispatch<React.SetStateAction<boolean>>
}

const PaymentsComponent: React.FC<PaymentFormProps> = ({ houseId, billId, totalBill, pendingBill, setAddPopup }) => {
    const methods = useForm<PaymentFormProps>({
        defaultValues: { houseId, billId, totalBill, pendingBill },
    });


    const auth = useAuth()
    const error = useErrorContext()
    const success = useSuccessContext()


    const VerifyTransaction = (paymentId: string, orderId: string, paySignature: string) => {
        TransactionActions.VerifyTransaction({ paymentId: paymentId, orderId: orderId, paySignature: paySignature }).then(res => {
            if (res.payload === true) {
                success.handleSuccess(res.message || "success");
                setAddPopup(false)
            } else {
                error.handleError({ code: res.errorCode || "", message: res.errorMessage || res.message || "", error: true });
                setAddPopup(false)
            }
        })
    }

    const handlePayment = async (formData: any) => {

        var payload = {
            houseId: houseId,
            billingId: billId,
            description: formData['description'],
            received: formData['received']
        } as any
        TransactionActions.AddTransaction(payload)
            .then((res) => {
                if (res.payload) {
                    const amount = res.payload.received * 100; // Ensure this is in paise
                    const order_id = res.payload.orderId;
                    const razorpayKey = getRazorpayKey();

                    if (!razorpayKey) {
                        error.handleError({
                            code: "WM-RAZORPAY-KEY",
                            message: "Razorpay public key is not configured for the web app.",
                            error: true,
                        });
                        return;
                    }

                    // Options for Razorpay payment gateway
                    const options = {
                        key: razorpayKey,
                        amount: amount.toString(), // Amount in paise
                        currency: "INR",
                        name: 'SMS',
                        description: formData['description'],
                        image: `${process.env.PUBLIC_URL}/logo/smsLabLogo-bg.png`, // Fixed typo
                        order_id: order_id,
                        handler: function (response: any) {
                            VerifyTransaction(response.razorpay_payment_id, response.razorpay_order_id, response.razorpay_signature);
                        },
                        prefill: {
                            name: `${auth.loggedInUser?.firstName} ${auth.loggedInUser?.lastName}`,
                            email: auth.loggedInUser?.email || "",
                            contact: auth.loggedInUser?.phone || "",
                        },
                        notes: {
                            address: formData['description'],
                        },
                        theme: {
                            color: '#F37254',
                        },
                    };

                    // Initialize Razorpay
                    const razorpay = new (window as any).Razorpay(options);
                    razorpay.open();
                } else {
                    console.error('Failed to add transaction', res);
                    // Display an error message to the user
                }
            })
            .catch((error) => {
                console.error('Error adding transaction', error);
                // Display an error message to the user
            });



    }

    const formDataProp: FormInputFieldProps<any>[][] = [[
        {
            label: 'Total Bill for this month',
            name: 'bill',
            isRequired: true,
            type: 'double',
            value: totalBill,
            registerName: `bill` as const,
            gridItem: { xs: 12, sm: 12 }
        },
        {
            label: 'Pending Bill to be paid',
            name: 'pendingBill',
            type: 'double',
            isRequired: true,
            value: pendingBill,
            registerName: `pendingBill` as const,
            gridItem: { xs: 12, sm: 12 }
        },
        {
            label: 'Description',
            name: 'description',
            isRequired: true,
            registerName: `description` as const,
            gridItem: { xs: 12, sm: 12 }
        },
        {
            label: 'Amount you want to pay',
            name: 'received',
            type: 'double',
            isRequired: true,
            value: pendingBill,
            registerName: `received` as const,
            gridItem: { xs: 12, sm: 12 }
        },
    ]]

    const gridTitle: GridTitleProp = {
        title: 'Payment Transaction',
        xs: 12,
        sm: 12,
        variant: 'h6',
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
    };

    return <FormProvider {...methods}>
        <form onSubmit={methods.handleSubmit((data) => handlePayment(data))}>
            <GridForm
                items={formDataProp}
                xs={12}
                spacing={2}
                title={gridTitle}
                innerItem={gridInnerItem}
            />
            <Grid container justifyContent="flex-end" spacing={2}>
                <Grid item>
                    <Button
                        type="submit"
                        variant="contained"
                        sx={{ mt: 3, mb: 2 }}
                    >
                        {'Pay'}
                    </Button>
                </Grid>
                <Grid item>
                    <Button
                        type="submit"
                        onClick={(e) => {
                            setAddPopup(false)
                        }}
                        style={{ backgroundColor: "red" }}
                        variant="contained"
                        sx={{ mt: 3, mb: 2 }}
                    >
                        Cancel
                    </Button>
                </Grid>
            </Grid>
        </form>
    </FormProvider >;
}

export default PaymentsComponent
