import NavBar from '@/components/NavBar';
import Hero from '@/components/Hero';
import ProductShowcase from '@/components/ProductShowcase';
import PlatformPillars from '@/components/PlatformPillars';
import Features from '@/components/Features';
import HowItWorks from '@/components/HowItWorks';
import Roadmap from '@/components/Roadmap';
import EarlyAccess from '@/components/EarlyAccess';
import Footer from '@/components/Footer';

export default function Home() {
  return (
    <>
      <NavBar />
      <main>
        <Hero />
        <ProductShowcase />
        <PlatformPillars />
        <Features />
        <HowItWorks />
        <Roadmap />
        <EarlyAccess />
        <Footer />
      </main>
    </>
  );
}
