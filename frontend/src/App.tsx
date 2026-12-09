import { Button, ConfigProvider, Layout, Menu, Typography } from 'antd';
import arEG from 'antd/locale/ar_EG';
import enUS from 'antd/locale/en_US';
import { useTranslation } from 'react-i18next';
import { directionOf, setLanguage } from './i18n';

export default function App() {
  const { t, i18n } = useTranslation();
  const lang = i18n.language;
  const dir = directionOf(lang);

  return (
    <ConfigProvider direction={dir} locale={lang === 'ar' ? arEG : enUS}>
      <Layout style={{ minHeight: '100vh' }}>
        <Layout.Header style={{ display: 'flex', alignItems: 'center', gap: 16 }}>
          <Typography.Text style={{ color: '#fff', fontWeight: 600 }}>{t('app.title')}</Typography.Text>
          <Menu
            theme="dark"
            mode="horizontal"
            style={{ flex: 1 }}
            items={[
              { key: 'risks', label: t('nav.risks') },
              { key: 'units', label: t('nav.units') },
              { key: 'events', label: t('nav.events') },
              { key: 'audit', label: t('nav.audit') },
            ]}
          />
          <Button onClick={() => setLanguage(lang === 'ar' ? 'en' : 'ar')}>{t('lang.switch')}</Button>
        </Layout.Header>
        <Layout.Content style={{ padding: 24 }}>
          <Typography.Paragraph>{t('home.welcome')}</Typography.Paragraph>
        </Layout.Content>
      </Layout>
    </ConfigProvider>
  );
}
