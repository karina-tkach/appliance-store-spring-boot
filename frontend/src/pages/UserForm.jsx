import React, {useEffect, useState} from 'react';
import {useNavigate, useParams} from 'react-router-dom';
import {useForm} from 'react-hook-form';
import {GenericForm} from "./GenericForm.jsx";
import api from "../api/api.js";
import LoadingPage from "./LoadingPage.jsx";
import {useTranslation} from "react-i18next";

export default function UserForm() {
    const {id} = useParams();
    const isEdit = Boolean(id);
    const navigate = useNavigate();
    const [serverError, setServerError] = useState('');
    const [userLoading, setUserLoading] = useState(false);
    const {t} = useTranslation();

    const {
        register,
        handleSubmit,
        reset,
        watch,
        formState: {errors}
    } = useForm({
        defaultValues: {
            name: '',
            email: '',
            password: null,
            role: null
        }
    });


    useEffect(() => {
        const loadData = async () => {
            let url = `/users/${id}`;
            setUserLoading(true);
            try {
                const response = await api.get(url);
                const data = response.data;
                reset({
                    name: data.name || '',
                    email: data.email || '',
                    password: null,
                    role: data.role || null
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
                setUserLoading(false);}
        };

        if (isEdit) loadData();

    }, [id, isEdit, reset, navigate]);

    const onSubmit = async (data) => {
        setServerError('');
        if (isAdmin) {
            data.role = "ROLE_ADMIN";
        }

        try {
            if (isEdit) {
                await api.put(`/users/${id}`, data)
            }
            else {
                await api.post("/users", data)
            }
            navigate("/users")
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

    const role = watch("role");
    const isAdmin = role === "ROLE_ADMIN";

    const fields = [
        {name: "name", label: t("auth.name"), type: "text", required: true, pattern: {
                value: /^[A-ZА-ЯЄЇҐІ][a-zа-яєґії]{1,29}(?: [A-ZА-ЯҐЄЇІ][a-zа-яєґїі]*)?$/,
                message: t("auth.nameValidation")
            }},
        {name: "email", label: t("auth.email"), type: "email", required: true},
        {name: "password", label: t("auth.password"), type: "password", required: !isEdit, pattern: {
                value: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[A-Za-z\d]{8,20}$/,
                message: t("auth.passwordValidation")
            }},
        {
            name: 'role',
            label: t("user.role"),
            type: 'select',
            options: [
                {value: 'ROLE_CLIENT', label: t("user.roles.client")},
                {value: 'ROLE_EMPLOYEE', label: t("user.roles.employee")},
            ],
            required: true,
            onlyWhenEdit: true,
            disabled: isAdmin,
        },
    ];

    if (userLoading) {
        return <LoadingPage/>;
    }

    return (
        <GenericForm
            fields={fields}
            isEdit={isEdit}
            entityName= {isEdit ? t("user.entityName") : t("user.newEntity")}
            onSubmit={onSubmit}
            cancelPath="/users"
            serverError={serverError}
            register={register}
            handleSubmit={handleSubmit}
            errors={errors}
        />
    );
}