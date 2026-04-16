import React, { useRef, useCallback } from "react";
import {
    Truck,
    ShieldCheck,
    Headset,
    Factory,
    ArrowLeft,
    ArrowRight,
} from "lucide-react";
import { Link } from "react-router-dom";
import { Swiper, SwiperSlide } from "swiper/react";
import { Navigation, Autoplay } from "swiper/modules";
import "swiper/css";
import "swiper/css/navigation";
import { useTranslation } from "react-i18next";

const images = [
    { id: 1, image: "appliance1.jpg", alt: "Lion resting" },
    { id: 2, image: "appliance2.jpg", alt: "Elephants walking" },
    { id: 3, image: "appliance3.jpg", alt: "Colorful parrots" },
    { id: 4, image: "appliance4.jpg", alt: "Giraffes eating leaves" },
    { id: 5, image: "appliance5.jpg", alt: "Pandas playing" },
];

const HomePage = () => {
    const sliderRef = useRef(null);
    const { t } = useTranslation();

    const handlePrev = useCallback(() => {
        if (sliderRef.current) {
            sliderRef.current.swiper.slidePrev();
        }
    }, []);

    const handleNext = useCallback(() => {
        if (sliderRef.current) {
            sliderRef.current.swiper.slideNext();
        }
    }, []);

    return (
        <div className="min-h-screen bg-gray-50">
            <section className="bg-[#cbe4f2] py-20">
                <div className="container mx-auto text-center">
                    <h2 className="text-[45px] text-[#1e2c75] font-extrabold tracking-tight mb-4">{t("welcomeTitle")}</h2>
                    <p className="text-gray-700 text-[18px] mb-8">
                        {t("welcomeText")}
                    </p>
                    <Link className="bg-[#1e2c75] text-white py-3 px-6 rounded-lg hover:bg-blue-800 transition"  to="/appliances">{t("orderNow")}</Link>
                    <Link className="bg-[#1e2c75] text-white py-3 px-6 ml-5 rounded-lg hover:bg-blue-800 transition"  to="/manufacturers">{t("ourManufacturers")}</Link>
                    <img src="/18489.jpg" className="w-[65%] mt-10 object-cover mx-auto rounded-xl" alt="Appliances"/>
                </div>
            </section>

            <section id="about" className="py-20 bg-white">
                <div className="container mx-auto px-4">
                    <h3 className="text-4xl font-extrabold text-[#1e2c75] text-center mb-12">
                        {t("whyChooseUs")}
                    </h3>

                    <div className="grid grid-cols-1 md:grid-cols-2 gap-8 max-w-4xl mx-auto">
                        <div className="flex items-start gap-4">
                            <ShieldCheck className="w-8 h-8 text-blue-600" />
                            <div>
                                <h4 className="font-semibold text-lg mb-1">{t("trustedQuality")}</h4>
                                <p className="text-gray-600">
                                    {t("trustedQualityText")}
                                </p>
                            </div>
                        </div>
                        <div className="flex items-start gap-4">
                            <Factory className="w-8 h-8 text-blue-600" />
                            <div>
                                <h4 className="font-semibold text-lg mb-1">{t("topManufacturers")}</h4>
                                <p className="text-gray-600">
                                    {t("topManufacturersText")}
                                </p>
                            </div>
                        </div>
                        <div className="flex items-start gap-4">
                            <Truck className="w-8 h-8 text-blue-600" />
                            <div>
                                <h4 className="font-semibold text-lg mb-1">{t("fastDelivery")}</h4>
                                <p className="text-gray-600">
                                    {t("fastDeliveryText")}
                                </p>
                            </div>
                        </div>
                        <div className="flex items-start gap-4">
                            <Headset className="w-8 h-8 text-blue-600" />
                            <div>
                                <h4 className="font-semibold text-lg mb-1">{t("customerSupport")}</h4>
                                <p className="text-gray-600">
                                    {t("customerSupportText")}
                                </p>
                            </div>
                        </div>
                    </div>
                </div>
            </section>

            <section className="bg-[#cbe4f2] py-20">
                <div className="container mx-auto text-center">
                    <h3 className="text-4xl font-extrabold text-[#1e2c75] text-center mb-12">
                        {t("gallery")}
                    </h3>
                    <Swiper
                        ref={sliderRef}
                        modules={[Navigation, Autoplay]}
                        spaceBetween={20}
                        slidesPerView={1}
                        breakpoints={{
                            640: {slidesPerView: 1},
                            768: {slidesPerView: 2},
                            1024: {slidesPerView: 3},
                        }}
                        loop={true}
                        autoplay={{delay: 4000, disableOnInteraction: false}}
                    >
                        {images.map(({id, image, alt}) => (
                            <SwiperSlide key={id} className="overflow-hidden rounded-lg">
                                <img
                                    src={`/${image}`}
                                    alt={alt}
                                    className="w-full h-64 object-cover transition-transform duration-500 hover:scale-105"
                                />
                            </SwiperSlide>
                        ))}
                    </Swiper>
                    <div className="flex justify-center items-center gap-4 mt-6">
                        <button
                            className="border cursor-pointer border-[#1e2c75] w-[50px] h-[50px] p-3 rounded-full shadow hover:bg-gray-300 transition-all"
                            onClick={handlePrev}
                            aria-label="Previous Slide"
                        >
                            <ArrowLeft className="w-6 h-6 text-[#1e2c75]"/>
                        </button>
                        <button
                            className="border cursor-pointer border-[#1e2c75] w-[50px] h-[50px] p-3 rounded-full shadow hover:bg-gray-300 transition-all"
                            onClick={handleNext}
                            aria-label="Next Slide"
                        >
                            <ArrowRight className="w-6 h-6 text-[#1e2c75]"/>
                        </button>
                </div>
                </div>
            </section>
        </div>
    );
};

export default HomePage;
