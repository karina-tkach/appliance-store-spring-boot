import { useForm } from 'react-hook-form';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import {register as registerUser} from "../api/authService.js";
import {useTranslation} from "react-i18next";

export default function RegisterPage() {
    const { register, handleSubmit, formState: { errors } } = useForm();
    const [serverError, setServerError] = useState('');
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();
    const { setUser } = useAuth();
    const {t} = useTranslation();

    const onSubmit = async (data) => {
        setLoading(true);
        setServerError('');

        try {
            const user = await registerUser(data);
            setUser(user);
            navigate("/");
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
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="min-h-[80vh] flex items-center justify-center bg-blue-50 px-4">
            <div className="w-full max-w-md bg-white rounded-2xl shadow-lg p-8 border border-green-200">
                <h2 className="text-3xl font-bold text-[#1e2c75] text-center mb-6">{t("auth.registerTitle")}</h2>

                {serverError && (
                    <div className="mb-4 text-red-700 bg-red-100 border border-red-300 rounded p-3 text-sm">
                        {serverError}
                    </div>
                )}

                <form onSubmit={handleSubmit(onSubmit)} className="space-y-5" noValidate>
                    <div>
                        <label htmlFor="name" className="block text-sm font-medium text-green-900 mb-1">{t("auth.name")}</label>
                        <input
                            id="name"
                            type="text"
                            {...register('name', {required: t("auth.nameRequired"),
                                pattern: {
                                    value: /^[A-ZА-ЯЄЇҐІ][a-zа-яєґії]{1,29}(?: [A-ZА-ЯҐЄЇІ][a-zа-яєґїі]*)?$/,
                                    message: t("auth.nameValidation")
                                }})}
                            className={`w-full border rounded-lg px-4 py-2 focus:outline-none focus:ring ${
                                errors.name ? 'border-red-500 focus:ring-red-200' : 'border-[#1e2c75] focus:ring-[#1e2c75]'
                            }`}
                            autoFocus
                        />
                        {errors.name && (
                            <p className="text-red-600 text-sm mt-1">{errors.name.message}</p>
                        )}
                    </div>

                    <div>
                        <label htmlFor="email" className="block text-sm font-medium text-green-900 mb-1">{t("auth.email")}</label>
                        <input
                            id="email"
                            type="email"
                            {...register('email', {required: t("auth.emailRequired")})}
                            className={`w-full border rounded-lg px-4 py-2 focus:outline-none focus:ring ${
                                errors.email ? 'border-red-500 focus:ring-red-200' : 'border-[#1e2c75] focus:ring-[#1e2c75]'
                            }`}
                        />
                        {errors.email && (
                            <p className="text-red-600 text-sm mt-1">{errors.email.message}</p>
                        )}
                    </div>

                    <div>
                        <label htmlFor="password"
                               className="block text-sm font-medium text-green-900 mb-1">{t("auth.password")}</label>
                        <input
                            id="password"
                            type="password"
                            {...register('password', {required: t("auth.passwordRequired"),
                                pattern: {
                                value: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[A-Za-z\d]{8,20}$/,
                                message: t("auth.passwordValidation")
                            }})}
                            className={`w-full border rounded-lg px-4 py-2 focus:outline-none focus:ring ${
                                errors.password ? 'border-red-500 focus:ring-red-200' : 'border-[#1e2c75] focus:ring-[#1e2c75]'
                            }`}
                        />
                        {errors.password && (
                            <p className="text-red-600 text-sm mt-1">{errors.password.message}</p>
                        )}
                    </div>

                    <button
                        type="submit"
                        disabled={loading}
                        className="w-full bg-[#1e2c75] cursor-pointer text-white py-2 rounded-lg font-medium hover:bg-blue-900 transition disabled:opacity-50"
                    >
                        {loading ? t("auth.registering") : t("auth.register")}
                    </button>
                </form>
            </div>
        </div>
    );
}