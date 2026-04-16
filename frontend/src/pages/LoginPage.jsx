import { useForm } from 'react-hook-form';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import {login} from "../api/authService.js";
import {useTranslation} from "react-i18next";

export default function LoginPage() {
    const { register, handleSubmit, formState: { errors } } = useForm();
    const [serverError, setServerError] = useState('');
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();
    const { setUser } = useAuth();
    const {t} = useTranslation();

    const onSubmit = async (data) => {
        setServerError('');
        setLoading(true);

        try {
            const user = await login(data);
            setUser(user);
            navigate("/");
        } catch (err) {
            const status = err.response?.status || 500;
            const message = err.response?.data?.message || t("errorText");
            if (status === 400 || status === 401) {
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
        <div className="min-h-[82vh] flex items-center justify-center bg-blue-100 px-4">
            <div className="w-full max-w-md bg-white rounded-2xl shadow-lg p-8 border border-blue-300">
                <h2 className="text-3xl font-bold text-[#1e2c75] text-center mb-6">{t("auth.loginTitle")}</h2>

                {serverError && (
                    <div className="mb-4 text-red-700 bg-red-100 border border-red-300 rounded p-3 text-sm">
                        {serverError}
                    </div>
                )}

                <form onSubmit={handleSubmit(onSubmit)} className="space-y-5" noValidate>
                    <div>
                        <label htmlFor="email" className="block text-sm font-medium text-blue-900 mb-1">{t("auth.email")}</label>
                        <input
                            id="email"
                            type="email"
                            {...register('username', {required: t("auth.emailRequired")})}
                            className={`w-full border rounded-lg px-4 py-2 focus:outline-none focus:ring ${
                                errors.username ? 'border-red-500 focus:ring-red-200' : 'border-blue-300 focus:ring-blue-300'
                            }`}
                            autoFocus
                        />
                        {errors.username && (
                            <p className="text-red-600 text-sm mt-1">{errors.username.message}</p>
                        )}
                    </div>

                    <div>
                        <label htmlFor="password"
                               className="block text-sm font-medium text-blue-900 mb-1">{t("auth.password")}</label>
                        <input
                            id="password"
                            type="password"
                            {...register('password', {required: t("auth.passwordRequired")})}
                            className={`w-full border rounded-lg px-4 py-2 focus:outline-none focus:ring ${
                                errors.password ? 'border-red-500 focus:ring-red-200' : 'border-blue-300 focus:ring-blue-300'
                            }`}
                        />
                        {errors.password && (
                            <p className="text-red-600 text-sm mt-1">{errors.password.message}</p>
                        )}
                    </div>

                    <button
                        type="submit"
                        disabled={loading}
                        className="w-full bg-[#1e2c75] text-white py-2 rounded-lg font-medium hover:bg-blue-900 cursor-pointer transition disabled:opacity-50"
                    >
                        {loading ? t("auth.logging") : t("auth.login")}
                    </button>
                </form>
            </div>
        </div>
    );
}