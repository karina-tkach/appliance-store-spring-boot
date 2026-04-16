import {useSearchParams, Link, useNavigate} from 'react-router-dom';
import { useEffect, useState } from 'react';
import {
    CheckCircle,
    CreditCard,
    User,
    LucideMail
} from 'lucide-react';
import LoadingPage from "./LoadingPage.jsx";
import api from "../api/api.js";
import {useTranslation} from "react-i18next";

const SuccessPage = () => {
    const [searchParams] = useSearchParams();
    const session_id = searchParams.get('session_id');
    const navigate = useNavigate();
    const [loading, setLoading] = useState(false);
    const [sessionDetails, setSessionDetails] = useState(null);
    const {t} = useTranslation();

    useEffect(() => {
        if (!session_id) return;

        const fetchSessionDetails = async () => {
            setLoading(true);
            try {
                const response = await api.get(`/stripe/get-session?session_id=${session_id}`);
                const data = response.data;
                setSessionDetails(data);
            }
            catch (err) {
                const status = err.response?.status || 500;
                const message = err.response?.data?.message || t("errorText");
                    navigate('/error', {
                        state: {
                            message: message,
                            code: status
                        }
                    });
            }
            finally {
                setLoading(false);
            }
        };

        fetchSessionDetails();
    }, [session_id, navigate]);

    if (loading) {
        return <LoadingPage/>;
    }

    const { metadata, amount_total } = sessionDetails ?? {};

    return (
        <div className="h-[80vh] max-h-[92vh] bg-background flex items-center justify-center p-4">
            <div className="bg-white p-6 rounded-2xl shadow-xl max-w-md w-full border border-muted">
                <div className="flex items-center justify-center mb-4 text-green-600">
                    <CheckCircle className="w-10 h-10" />
                </div>
                <h1 className="text-2xl font-bold text-center mb-2">{t("payment.successTitle")}</h1>
                <p className="text-muted-foreground text-center mb-6">{t("payment.successText")} <br/>{t("payment.successInfo")}</p>

                {sessionDetails && <div className="space-y-3 text-lg text-gray-700">
                    <div className="flex items-center gap-2">
                        <User className="text-blue-600 w-5 h-5"/>
                        <span><strong>{t("payment.name")}:</strong> {metadata.fullName}</span>
                    </div>
                    <div className="flex items-center gap-2">
                        <LucideMail className="text-blue-600 w-5 h-5"/>
                        <span><strong>{t("payment.email")}:</strong> {metadata.email}</span>
                    </div>
                    <div className="flex items-center gap-2">
                        <CreditCard className="text-yellow-600 w-5 h-5"/>
                        <span><strong>{t("payment.paid")}:</strong> ₴{(amount_total / 100).toFixed(2)}</span>
                    </div>
                </div>
                }

                <Link
                    to="/"
                    className="mt-6 inline-flex items-center justify-center gap-2 bg-green-600 text-white px-4 py-2 rounded-xl hover:bg-green-600/90 transition-colors w-full"
                >
                    {t("returnHome")}
                </Link>
            </div>
        </div>
    );
};

export default SuccessPage;