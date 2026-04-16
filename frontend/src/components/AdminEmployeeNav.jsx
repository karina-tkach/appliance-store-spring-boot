import {Link} from "react-router-dom";
import {Users, Factory, PackageSearch, PackageOpen} from "lucide-react";
import {useTranslation} from "react-i18next";

export default function AdminEmployeeNav({isAdmin = false}) {
    const { t } = useTranslation();
    return (
        <>
            <div className="w-[2px] h-6 bg-white"></div>
            {isAdmin && (<Link to="/users" className="flex items-center gap-1 hover:text-blue-200 transition">
                <Users className="w-5 h-5"/>
                {t("users")}
            </Link>)}
            <Link to="/admin/manufacturers" className="flex items-center gap-1 hover:text-blue-200 transition">
                <Factory className="w-5 h-5"/>
                {t("manufacturers")}
            </Link>
            <Link to="/admin/appliances" className="flex items-center gap-1 hover:text-blue-200 transition">
                <PackageSearch className="w-5 h-5"/>
                {t("appliances")}
            </Link>
            <Link to="/admin/orders" className="flex items-center gap-1 hover:text-blue-200 transition">
                <PackageOpen className="w-5 h-5"/>
                {t("orders")}
            </Link>
        </>
    );
}