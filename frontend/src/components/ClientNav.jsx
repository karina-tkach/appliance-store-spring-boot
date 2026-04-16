import { Link } from "react-router-dom";
import {Factory, PackageOpen, PackageSearch, ShoppingCart} from "lucide-react";
import {useTranslation} from "react-i18next";

export default function ClientNav({isLoggedIn}) {
    const { t } = useTranslation();
    return (
        <>
            <Link to="/appliances" className="flex items-center gap-1 hover:text-blue-200 transition">
                <Factory className="w-5 h-5" />
                {t("appliances")}
            </Link>
            <Link to="/manufacturers" className="flex items-center gap-1 hover:text-blue-200 transition">
                <PackageSearch className="w-5 h-5" />
                {t("manufacturers")}
            </Link>
            {isLoggedIn &&
                <>
                <Link to="/cart" className="flex items-center gap-1 hover:text-blue-200 transition">
                <ShoppingCart className="w-5 h-5" />
                    {t("cart")}
                </Link>
                <Link to="/my-orders" className="flex items-center gap-1 hover:text-blue-200 transition">
                <PackageOpen className="w-5 h-5" />
                    {t("myOrders")}
                </Link>
                </>
            }
        </>
    );
}