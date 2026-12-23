import React from 'react';
import { LoginHero } from '../../components/auth/LoginHero';
import { LoginForm } from '../../components/auth/LoginForm';

export const LoginPage: React.FC = () => {
  return (
    <div className="min-h-screen w-full flex flex-col lg:flex-row bg-[#f0f5fa] relative overflow-x-hidden">
      <div className="w-full lg:w-[54%] lg:min-h-screen lg:sticky lg:top-0 shrink-0 overflow-hidden flex">
        <LoginHero />
      </div>
      <div className="w-full lg:w-[46%] flex-1 lg:min-h-screen relative flex items-center justify-center p-4 sm:p-8 lg:p-12 overflow-hidden bg-[#edf3f9]">
        <div className="absolute -top-24 -right-24 w-[420px] h-[420px] rounded-full bg-[#dbeafe]/70 pointer-events-none" />
        <div className="absolute -bottom-24 -left-24 w-[360px] h-[360px] rounded-full bg-[#dbeafe]/60 pointer-events-none" />
        <div className="relative z-10 w-full flex justify-center">
          <LoginForm />
        </div>
      </div>
    </div>
  );
};
