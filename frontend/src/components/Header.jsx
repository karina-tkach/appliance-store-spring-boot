import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../contexts/AuthContext";
import React from "react";
import AdminEmployeeNav from "./AdminEmployeeNav.jsx";
import AuthNav from "./AuthNav.jsx";
import ClientNav from "./ClientNav.jsx";
import {useTranslation} from "react-i18next";
import { Globe } from "lucide-react";

export default function Header() {
    const { user, loading, logout } = useAuth();
    console.log(user);
    const navigate = useNavigate();
    const isLoggedIn = user && user.name !== null;
    const isAdmin = user?.role.includes("ADMIN");
    const isEmployee = user?.role.includes("EMPLOYEE");
    const isClient = user?.role.includes("CLIENT");
    const { t, i18n } = useTranslation();

    const handleLogout = async () => {
        try {
            await logout();
            navigate("/login");
        } catch {
            navigate('/error', {
                state: {
                    message: "Something went wrong",
                    code: 500
                }
            });
        }
    };

    const handleChangeLanguage = (e) => {
        i18n.changeLanguage(e.target.value);
    };

    if (loading) {
        return <></>;
    }
    return (
        <header className="bg-[#1e2c75] text-white p-6">
            <div className="container mx-auto flex justify-between items-center">
                <h1 className="text-2xl font-bold"><Link to="/">{t("shopName")}</Link></h1>
                <nav className="flex items-center gap-6 text-white font-medium">
                    {(isAdmin || isEmployee) && <AdminEmployeeNav isAdmin={isAdmin}/>}
                    {(!isLoggedIn || isClient) && <ClientNav isLoggedIn={isLoggedIn}/>}
                    <AuthNav isLoggedIn={isLoggedIn} onLogout={handleLogout} />
                    <div className="ml-4 flex items-center gap-2 bg-white text-[#1e2c75] rounded px-2 py-1">
                        <Globe className="w-5 h-5"/>
                        <select
                            value={i18n.language}
                            onChange={handleChangeLanguage}
                            className="bg-transparent outline-none cursor-pointer"
                        >
                            <option value="en">EN</option>
                            <option value="ua">UA</option>
                        </select>
                    </div>
                </nav>
            </div>
        </header>
    );
}