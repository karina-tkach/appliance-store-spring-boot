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
    const [applianceLoading, setApplianceLoading] = useState(false);
    const [manufacturersLoading, setManufacturersLoading] = useState(false);
    const [manufacturers, setManufacturers] = useState([]);
    const {t} = useTranslation();

    const {
        register,
        handleSubmit,
        reset,
        watch,
        setValue,
        formState: {errors}
    } = useForm({
        defaultValues: {
            name: '',
            category: '',
            modelCode: '',
            manufacturer: '',
            powerType: '',
            characteristic: '',
            description: '',
            power: '',
            price: '',
            quantityAvailable: '',
            image: null
        }
    });


    useEffect(() => {
        const loadData = async () => {
            let url = `/appliances/${id}`;
            setApplianceLoading(true);
            try {
                const response = await api.get(url);
                const data = response.data;
                reset({
                    name: data.name || '',
                    category: data.category || '',
                    modelCode: data.modelCode || '',
                    manufacturer: data.manufacturer ? data.manufacturer.id.toString() : '',
                    powerType: data.powerType || '',
                    characteristic: data.characteristic || '',
                    description: data.description || '',
                    power: data.power || '',
                    price: data.price || '',
                    quantityAvailable: data.quantityAvailable || ''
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
                setApplianceLoading(false);}
        };

        if (isEdit) loadData();

    }, [id, isEdit, reset, navigate]);

    useEffect(() => {
        const loadData = async () => {
            let url = "/manufacturers/all";
            setManufacturersLoading(true);

            try {
                const response = await api.get(url);
                const data = response.data;
                setManufacturers(data || []);
                const currentManufacturerId = watch('manufacturer');
                const isStillValid = data.some(e => e.id.toString() === currentManufacturerId);

                if (!isStillValid) {
                    setValue('manufacturer', '');
                }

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
                setManufacturersLoading(false); }
        };

        loadData();

    }, [navigate]);

    const onSubmit = async (data) => {
        const selectedManufacturer = manufacturers.find(e => e.id.toString() === data.manufacturer);
        if (!selectedManufacturer) {
            setServerError(t("manufacturerNotFound"));
            return;
        }
        data.manufacturer = selectedManufacturer;

        setServerError('');

        const formData = new FormData();

        const appliancePayload = {
            name: data.name,
            category: data.category,
            modelCode: data.modelCode,
            manufacturer: data.manufacturer,
            powerType: data.powerType,
            characteristic: data.characteristic,
            description: data.description,
            power: data.power,
            price: data.price,
            quantityAvailable: data.quantityAvailable
        };

        formData.append("appliance", new Blob([JSON.stringify(appliancePayload)], {type: "application/json"}));

        if (data.image && data.image[0]) {
            formData.append('image', data.image[0]);
        }

        try {
            if (isEdit) {
                await api.put(`/appliances/${id}`, formData)
            }
            else {
                await api.post("/appliances", formData)
            }
            navigate("/admin/appliances")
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
        { name: "name", label: t("appliance.name"), type: "text", required: true,
            pattern: {
                value: /^.{1,50}$/,
                message: t("appliance.nameValidation")
            }},

        {
            name: "category",
            label: t("appliance.category"),
            type: "select",
            options: [
                { value: "BIG", label: t("appliance.categories.big") },
                { value: "MEDIUM", label: t("appliance.categories.medium") },
                { value: "SMALL", label: t("appliance.categories.small") }
            ],
            required: true
        },

        { name: "modelCode", label: t("appliance.modelCode"), type: "text", required: true,
            pattern: {
                value: /^.{8,15}$/,
                message: t("appliance.codeValidation")
            }},

        {
            name: "manufacturer",
            label: t("appliance.manufacturer"),
            type: "select",
            options: manufacturers.map(e => ({
                value: e.id,
                label: e.name
            })),
            required: true
        },

        {
            name: "powerType",
            label: t("appliance.powerType"),
            type: "select",
            options: [
                { value: "AC110", label: t("appliance.powerTypes.ac110") },
                { value: "AC220", label: t("appliance.powerTypes.ac220") },
                { value: "ACCUMULATOR", label: t("appliance.powerTypes.accumulator") }
            ],
            required: true
        },

        { name: "characteristic", label: t("appliance.characteristic"), type: "text", required: true,
            pattern: {
                value: /^.{5,50}$/,
                message: t("appliance.characteristicValidation")
            }},
        { name: "description", label: t("appliance.description"), type: "textarea", required: true,
            pattern: {
                value: /^.{30,600}$/,
                message: t("appliance.descriptionValidation")
            }},
        { name: "power", label: t("appliance.power"), type: "number", required: true, step: 1,
            min: {
                value: 1,
                message: t("appliance.minPowerValidation")
            },
            max: {
                value: 10000,
                message: t("appliance.maxPowerValidation")
            }},
        { name: "price", label: t("appliance.price"), type: "number", required: true, step: 0.01,
            min: {
                value: 0.01,
                message: t("appliance.minPriceValidation")
            },
            max: {
                value: 100000,
                message: t("appliance.maxPriceValidation")
            }},
        { name: "quantityAvailable", label: t("appliance.quantity"), type: "number", required: true, step: 1,
            min: {
                value: 0,
                message: t("appliance.minQuantityValidation")
            },
            max: {
                value: 1000,
                message: t("appliance.maxQuantityValidation")
            }},
        { name: "image", label: t("appliance.image"), type: "file", accept: "image/*", required: !isEdit }
    ];

    if (applianceLoading || manufacturersLoading) {
        return <LoadingPage/>;
    }

    return (
        <GenericForm
            fields={fields}
            isEdit={isEdit}
            entityName={t("order.appliance")}
            onSubmit={onSubmit}
            cancelPath="/admin/appliances"
            serverError={serverError}
            register={register}
            handleSubmit={handleSubmit}
            errors={errors}
            multipart={true}
        />
    );
}