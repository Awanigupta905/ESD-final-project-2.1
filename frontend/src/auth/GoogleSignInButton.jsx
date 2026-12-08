import { useEffect, useRef } from 'react';

const GOOGLE_SCRIPT_ID = 'google-identity-services';

export function GoogleSignInButton({ clientId, onCredential }) {
  const buttonRef = useRef(null);

  useEffect(() => {
    if (!clientId || !buttonRef.current) return undefined;

    function renderGoogleButton() {
      if (!window.google || !buttonRef.current) return;

      window.google.accounts.id.initialize({
        client_id: clientId,
        callback: ({ credential }) => onCredential(credential),
      });
      window.google.accounts.id.renderButton(buttonRef.current, {
        theme: 'outline',
        size: 'large',
        text: 'continue_with',
        shape: 'rectangular',
        width: Math.min(buttonRef.current.clientWidth, 390),
      });
    }

    const existingScript = document.getElementById(GOOGLE_SCRIPT_ID);
    if (window.google) {
      renderGoogleButton();
    } else if (existingScript) {
      existingScript.addEventListener('load', renderGoogleButton, { once: true });
    } else {
      const script = document.createElement('script');
      script.id = GOOGLE_SCRIPT_ID;
      script.src = 'https://accounts.google.com/gsi/client';
      script.async = true;
      script.defer = true;
      script.addEventListener('load', renderGoogleButton, { once: true });
      document.head.appendChild(script);
    }

    return () => {
      if (buttonRef.current) buttonRef.current.replaceChildren();
      window.google?.accounts?.id?.cancel();
    };
  }, [clientId, onCredential]);

  if (!clientId) return null;
  return <div className="google-button" ref={buttonRef} />;
}
