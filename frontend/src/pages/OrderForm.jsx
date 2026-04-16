import React, {useEffect, useState} from 'react';
import {useNavigate, useParams} from 'react-router-dom';
import {useForm} from 'react-hook-form';
import {GenericForm} from "./GenericForm.jsx";
import api from "../api/api.js";
import LoadingPage from "./LoadingPage.jsx";
import {useTranslation} from "react-i18next";

export default function OrderForm() {
    const {id} = useParams();
    const navigate = useNavigate();
    const [serverError, setServerError] = useState('');
    const [loading, setLoading] = useState(false);
    const [currentStatus, setCurrentStatus] = useState("");
    const {t} = useTranslation();

    const {
        register,
        handleSubmit,
        reset,
        formState: {errors}
    } = useForm({
        defaultValues: {
            status: '',
        }
    });


    useEffect(() => {
        const loadData = async () => {
            let url = `/orders/${id}`;
            setLoading(true);
            try {
                const response = await api.get(url);
                const data = response.data;
                const orderStatus = data.orderStatus;

                setCurrentStatus(orderStatus);
                reset({ status: "" });

            } catch (err) {
                const status = err.response?.status || 500;
                const message = err.response?.data?.message || t("errorText");
                navigate('/error', {
                    state: {
                        message: message,
                        code: status
                    }
                });
            } finally {
                setLoading(false);}
        };

        loadData();
    }, [id, reset, navigate]);

    const onSubmit = async (data) => {
        setServerError('');

        try {
            await api.patch(`/orders/${id}?status=${data.status}`)

            navigate("/admin/orders")
        } catch (err) {
            const status = err.response?.status || 500;
            const message = err.response?.data?.message || t("errorText");
            if (status === 400) {
                setServerError(message);
            } else {
                navigate('/error', {
                    state: {
                        message: message,
                        code: status
                    }
                });
            }
        }
    };

    const STATUS_TRANSITIONS = {
        PENDING: ["CONFIRMED", "CANCELLED"],
        PAID: ["CONFIRMED"],
        CONFIRMED: ["SHIPPED"],
        SHIPPED: ["DELIVERED", "CANCELLED"],
        DELIVERED: [],
        CANCELLED: [],
    };

    const fields = [
        {
            name: "status",
            label: t("order.status"),
            type: "select",
            required: true,
            options: (STATUS_TRANSITIONS[currentStatus] || []).map((s) => ({
                value: s,
                label: s,
            })),
        },
    ];

    if (loading) {
        return <LoadingPage/>;
    }

    return (
        <GenericForm
            fields={fields}
            isEdit={true}
            entityName={`${t("order.current")} ${currentStatus})`}
            onSubmit={onSubmit}
            cancelPath="/admin/orders"
            serverError={serverError}
            register={register}
            handleSubmit={handleSubmit}
            errors={errors}
        />
    );
}