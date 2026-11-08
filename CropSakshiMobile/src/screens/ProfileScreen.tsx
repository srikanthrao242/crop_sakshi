import React from 'react';
import { ScrollView, Text } from 'react-native';
import { api } from '../api/client';
import { Button, Panel, Row, styles } from '../components/UI';
import { useSession } from '../context/SessionContext';

export default function ProfileScreen() {
  const { t, user, lang, toggleLang, endSession, label } = useSession();
  return (
    <ScrollView contentContainerStyle={{ padding: 18, paddingBottom: 110 }}>
      <Text style={[styles.big, { marginBottom: 14 }]}>{t('profile')}</Text>
      <Panel>
        <Row title={lang === 'te' && user?.fullNameTe ? user.fullNameTe : user?.fullName ?? ''} meta={label('CS_PERMISSION_GROUP', user?.groupCode) || user?.groupCode} />
        <Row title={t('language')} onPress={toggleLang} />
        <Row title={t('serverUrl')} meta={api.getBaseUrl()} />
      </Panel>
      <Button title={t('signOut')} kind="danger" onPress={endSession} />
    </ScrollView>
  );
}
