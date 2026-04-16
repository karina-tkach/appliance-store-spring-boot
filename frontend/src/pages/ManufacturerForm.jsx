import React, {useEffect, useState} from 'react';
import {useNavigate, useParams} from 'react-router-dom';
import {useForm} from 'react-hook-form';
import {GenericForm} from "./GenericForm.jsx";
import api from "../api/api.js";
import LoadingPage from "./LoadingPage.jsx";
import {useTranslation} from "react-i18next";

export default function ApplianceForm() {
    const {id} = useParams();
    const isEdit = Boolean(id);
    const navigate = useNavigate();
    const [serverError, setServerError] = useState('');
    const [manufacturerLoading, setManufacturerLoading] = useState(false);
    const {t} = useTranslation();

    const {
        register,
        handleSubmit,
        reset,
        formState: {errors}
    } = useForm({
        defaultValues: {
            name: '',
        }
    });


    useEffect(() => {
        const loadData = async () => {
            let url = `/manufacturers/${id}`;
            setManufacturerLoading(true);
            try {
                const response = await api.get(url);
                const data = response.data;
                reset({
                    name: data.name || ''
                })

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
                setManufacturerLoading(false);}
        };

        if (isEdit) loadData();
    }, [id, isEdit, reset, navigate]);

    const onSubmit = async (data) => {
        setServerError('');

        try {
            if (isEdit) {
                await api.put(`/manufacturers/${id}`, data)
            }
            else {
                await api.post("/manufacturers", data)
            }
            navigate("/admin/manufacturers")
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

    const fields = [
        {name: "name", label: t("manufacturer.name"), type: "text", required: true,
            pattern: {
                value: /^.{1,30}$/,
                message: t("manufacturer.nameValidation")
            }},
    ];

    if (manufacturerLoading) {
        return <LoadingPage/>;
    }

    return (
        <GenericForm
            fields={fields}
            isEdit={isEdit}
            entityName={t("manufacturer.entityName")}
            onSubmit={onSubmit}
            cancelPath="/admin/manufacturers"
            serverError={serverError}
            register={register}
            handleSubmit={handleSubmit}
            errors={errors}
        />
    );
}