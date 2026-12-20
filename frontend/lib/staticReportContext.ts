import { createContext, useContext } from 'react';

export const StaticReportContext = createContext(false);
export const useStaticReport = () => useContext(StaticReportContext);
