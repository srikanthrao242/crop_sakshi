import React, { useState } from 'react';
import { KeyboardAvoidingView, Platform, Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { api } from '../api/client';
import { Session } from '../api/endpoints';
import { Banner, Button, Field } from '../components/UI';
import { useSession } from '../context/SessionContext';
import { theme } from '../theme/theme';

export default function LoginScreen() {
  const { t, startSession, toggleLang, srv } = useSession();
  const [mode, setMode] = useState<'farmer' | 'officer'>('farmer');
  const [phone, setPhone] = useState('+91');
  const [otpSent, setOtpSent] = useState(false);
  const [code, setCode] = useState('');
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [url, setUrl] = useState(api.getBaseUrl());
  const [showServer, setShowServer] = useState(false);
  const [busy, setBusy] = useState(false);
  const [msg, setMsg] = useState<{ text: string; tone: 'error' | 'info' } | null>(null);

  const run = async (fn: () => Promise<void>) => {
    setBusy(true); setMsg(null);
    try { await api.setBaseUrl(url); await fn(); } catch (e) { setMsg({ text: srv((e as Error).message), tone: 'error' }); } finally { setBusy(false); }
  };

  return (
    <KeyboardAvoidingView style={{ flex: 1, backgroundColor: theme.canvas }} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
      <ScrollView contentContainerStyle={s.wrap} keyboardShouldPersistTaps="handled">
        <Pressable onPress={toggleLang} style={s.lang}><Text style={s.langText}>{t('language')}</Text></Pressable>
        <Text style={s.brand}>{t('appName')}</Text>
        <Text style={s.tag}>{t('tagline')}</Text>

        <View style={s.tabs}>
          {(['farmer', 'officer'] as const).map(m => (
            <Pressable key={m} onPress={() => { setMode(m); setMsg(null); }} style={[s.tab, mode === m && s.tabOn]}>
              <Text style={[s.tabText, mode === m && { color: '#fff' }]}>{m === 'farmer' ? t('farmerLogin') : t('officerLogin')}</Text>
            </Pressable>
          ))}
        </View>

        {msg && <Banner text={msg.text} tone={msg.tone} />}

        {mode === 'farmer' ? (
          !otpSent ? (<>
            <Field label={t('phone')} value={phone} onChangeText={setPhone} keyboardType="phone-pad" autoComplete="tel" maxLength={13} />
            <Button title={t('sendOtp')} busy={busy} disabled={phone.replace(/\D/g, '').length < 12}
              onPress={() => run(async () => {
                const r = await Session.requestOtp(phone.replace(/\s/g, ''));
                setOtpSent(true);
                if (r.payload.devHint) setMsg({ text: srv(r.payload.devHint), tone: 'info' });
              })} />
          </>) : (<>
            <Text style={s.sentTo}>{phone}</Text>
            <Field label={t('otp')} value={code} onChangeText={setCode} keyboardType="number-pad" maxLength={6} autoComplete="one-time-code" textContentType="oneTimeCode" />
            <Button title={t('verify')} busy={busy} disabled={code.length !== 6}
              onPress={() => run(async () => startSession((await Session.verifyOtp(phone.replace(/\s/g, ''), code)).payload))} />
            <Button title={t('changeNumber')} kind="secondary" onPress={() => { setOtpSent(false); setCode(''); }} />
          </>)
        ) : (<>
          <Field label={t('username')} value={username} onChangeText={setUsername} autoCapitalize="none" autoCorrect={false} />
          <Field label={t('password')} value={password} onChangeText={setPassword} secureTextEntry />
          <Button title={t('signIn')} busy={busy} disabled={!username || !password}
            onPress={() => run(async () => {
              const u = (await Session.login(username.trim(), password)).payload;
              if (!u.permissions.includes('CS_INSPECT_PARCEL')) throw new Error('This app is for field officers and farmers. Use the web portal.');
              await startSession(u);
            })} />
        </>)}

        <Pressable onPress={() => setShowServer(v => !v)} style={{ marginTop: 28 }}><Text style={s.server}>{t('serverUrl')} ▾</Text></Pressable>
        {showServer && <Field label={t('serverUrl')} value={url} onChangeText={setUrl} autoCapitalize="none" autoCorrect={false} keyboardType="url" />}
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

const s = StyleSheet.create({
  wrap: { padding: 24, paddingTop: 70 },
  lang: { position: 'absolute', top: 24, right: 24, padding: 8 },
  langText: { color: theme.primary, fontWeight: '700', fontSize: 15 },
  brand: { fontSize: 38, fontWeight: '800', color: theme.primaryDark },
  tag: { fontSize: 17, color: theme.inkSoft, marginBottom: 28, marginTop: 4 },
  tabs: { flexDirection: 'row', backgroundColor: theme.primaryPale, borderRadius: 14, padding: 4, marginBottom: 20 },
  tab: { flex: 1, minHeight: 48, alignItems: 'center', justifyContent: 'center', borderRadius: 11 },
  tabOn: { backgroundColor: theme.primary },
  tabText: { fontSize: 17, fontWeight: '700', color: theme.primaryDark },
  sentTo: { fontSize: 18, fontWeight: '700', color: theme.ink, marginBottom: 12 },
  server: { color: theme.muted, fontSize: 13 },
});
