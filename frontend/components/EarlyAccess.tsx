export default function EarlyAccess() {
  return (
    <section id="early-access" className="py-16 px-6 bg-white dark:bg-gray-950 text-center">
      <h2 className="text-2xl font-bold text-gray-900 dark:text-white">Run APIGuard locally</h2>
      <p className="mt-3 mb-6 text-gray-600 dark:text-gray-300">
        Compare sample contracts with the Java CLI or build the Docker image from source.
      </p>
      <a className="font-semibold text-blue-600 underline" href="https://github.com/gouravsukhija/apiguard#try-a-passing-comparison">
        Open the quickstart on GitHub
      </a>
    </section>
  );
}
