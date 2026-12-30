"""0.7.0'ın silahları: toplu tabanca, kollu tüfek, yarı otomatik pompalı, sessiz tüfek, bombaatar. Çizim bütünüyle bize ait."""
import math
from kit import Model


def _yuvarlak(m, part, r, z0, z1, mat, n=6, ic=.36, y=0., x=0.):
    """Delikli top: gövde ve ön yüzde yuvalar."""
    m.cyl(part, r, z0, z1, mat, y=y, x=x)
    for i in range(n):
        a = math.radians(60 * i + 30)
        px, py = x + math.cos(a) * r * .60, y + math.sin(a) * r * .60
        m.cyl(part, ic, z0 - .04, z0 + .02, 'dark', y=py, x=px)
        # yivler
        b = math.radians(60 * i)
        qx, qy = x + math.cos(b) * r * .96, y + math.sin(b) * r * .96
        m.bx(part, qx - .17, qx + .17, qy - .17, qy + .17, z0 + .5, z1 - .7, 'dark')


def rv44():
    from silahlar import grip, trigger
    m = Model('rv44'); s = 'steel'; d = 'dsteel'; w = 'rwood'
    # namlu: altında ejektör yuvası, üstünde havalandırmalı kaburga
    m.cyl('body', .60, -11.6, -2.8, s, y=.55); m.cyl('muzzle', .66, -11.9, -11.2, d, y=.55); m.cyl('muzzle', .34, -11.96, -11.8, 'dark', y=.55)
    m.b('body', .86, -.62, .2, -9.4, -2.8, s, paint=[('side', -9.2, -.34, -3.2, -.24, .62)]); m.cyl('body', .24, -9.2, -3.0, d, y=-.36)
    m.b('body', .52, 1.0, 1.42, -11.4, -2.6, s)
    for z in (-10.2, -8.4, -6.6, -4.8): m.b('body', .56, 1.04, 1.24, z, z + 1.1, 'dark')
    # çerçeve: topun üstünden ve altından geçen köprü
    m.b('body', 1.0, 1.32, 1.78, -2.9, 2.3, s); m.b('body', 1.2, -1.75, -1.25, -2.9, 2.4, s)
    m.cb('body', 1.26, -1.7, 1.7, -3.3, -2.5, s, .2)
    m.cb('body', 1.34, -1.8, 1.72, 1.5, 2.9, s, .24, paint=[('side', 1.6, -.9, 2.8, -.8, .66)])
    m.bx('body', -.86, -.6, -.2, .3, 1.7, 2.3, d)                         # mandal
    m.b('body', .9, -1.75, .3, 2.6, 3.5, s, rot=('x', 14, (0, -.6, 2.7)))
    # top
    _yuvarlak(m, 'drum', 1.42, -2.45, 1.45, d, y=.02); m.cyl('drum', .3, -3.0, -2.4, s, y=.02)
    for i in range(6):
        a = math.radians(60 * i + 30)
        m.cyl('drum', .40, 1.42, 1.5, 'brass', y=.02 + math.sin(a) * .85, x=math.cos(a) * .85)
    # hızlı doldurucu: altı mermi ve tutamağı
    for i in range(6):
        a = math.radians(60 * i + 30)
        x, y = math.cos(a) * .85, .02 + math.sin(a) * .85
        m.cyl('shell', .34, -1.6, 1.3, 'brass', y=y, x=x); m.cyl('shell', .28, -2.3, -1.6, 'copper', y=y, x=x)
    m.cyl('shell', 1.3, 1.3, 1.8, 'poly', y=.02); m.cyl('shell', .5, 1.8, 2.9, 'poly', y=.02)
    # horoz, tetik, tahta kabza
    m.b('hammer', .4, .6, 2.1, 2.7, 3.15, d, rot=('x', -26, (0, .6, 2.8))); m.b('hammer', .56, 1.95, 2.25, 2.9, 3.7, d, rot=('x', -26, (0, .6, 2.8)))
    trigger(m, -2.0, 1.3, -1.6, 1.7, w=.5, mat=s, tz=-.5, tm=d)
    r = ('x', -20, (0, -1.4, 1.6))
    tx = [('side', -9, -2.3 - i * .36, 9, -2.16 - i * .36, .72) for i in range(6)]
    m.b('body', 1.0, -5.9, -1.2, 1.4, 3.3, s, rot=r); m.b('body', 1.36, -5.6, -1.5, 1.28, 3.2, w, rot=r, paint=tx)
    m.b('body', 1.44, -6.2, -5.5, 1.2, 3.6, w, rot=r); m.b('body', 1.42, -3.5, -3.1, 2.0, 2.4, 'brass', rot=r)
    # nişangâh
    m.pair('iron2', .16, .46, 1.74, 2.18, 1.7, 2.1, d); m.pair('iron2', .22, .40, 1.92, 2.10, 2.08, 2.13, 'gdot', glow=True)
    m.b('iron2', .22, 1.4, 2.1, -11.2, -10.3, d); m.b('iron2', .16, 1.92, 2.08, -10.32, -10.25, 'rdot', glow=True)
    m.anchor = dict(muzzle=(0, .55, -11.96), optic=(0, 1.78, -.6), iron=(0, 2.08, 1.9), under=(0, -1.8, -4.6), laser=(.6, -.2, -5.0),
                    eject=(.8, .4, .2), rhand=(0, -3.6, 2.7), lhand=(-.6, -3.8, 1.8), mag=(0, .02, 0), charge=(0, 1.9, 3.2), hinge=(-1.0, -1.3, 0), hip=(3.8, -4.4, -11.0))
    return m


def lk30():
    from silahlar import trigger
    m = Model('lk30'); s = 'dsteel'; w = 'wood'
    # gövde: pirinç yanaklı, sağda atım penceresi
    m.cb('body', 1.44, -1.9, 1.15, -4.6, 2.8, 'steel', .24, paint=[('side', -4.4, -1.5, 2.6, -1.4, .66)])
    m.pair('body', .72, .78, -1.3, .1, -3.6, 1.6, 'brass'); m.bx('body', .74, .82, .2, .86, -3.2, -.4, 'dark')
    m.bx('bolt', .70, .80, .26, .8, -3.1, -.5, 'chrome'); m.b('bolt', .7, .3, .86, 1.8, 3.6, 'chrome')
    m.bx('shellgate', .76, .86, -1.0, -.3, -.2, 1.6, 'steel')
    # namlu ve altındaki boru şarjör
    m.cyl('body', .52, -21.4, -4.4, s, y=.55); m.cyl('body', .44, -19.8, -4.4, s, y=-.62); m.cyl('body', .5, -20.2, -19.6, 'steel', y=-.62)
    m.cyl('muzzle', .58, -21.8, -21.0, s, y=.55); m.cyl('muzzle', .3, -21.84, -21.6, 'dark', y=.55)
    m.b('body', .8, -1.0, 1.0, -18.4, -17.7, 'brass')
    # el kundağı
    m.cb('body', 1.6, -1.35, .5, -13.8, -4.6, w, .32, paint=[('side', -13.4, -.5, -5.2, -.4, .66)])
    m.b('body', 1.74, -1.2, .3, -12.2, -6.4, w); m.b('body', 1.7, -1.42, .62, -14.3, -13.7, 'brass')
    # kol: tetik korkuluğunun kendisi
    L = 'lever'
    m.b(L, .5, -3.5, -3.2, -1.9, 1.6, 'steel'); m.b(L, .5, -3.5, -1.8, -2.1, -1.8, 'steel')
    m.b(L, .5, -3.4, -1.8, 1.3, 1.6, 'steel'); m.b(L, .5, -4.9, -4.55, 1.9, 6.0, 'steel', rot=('x', -10, (0, -3.3, 1.5)))
    m.b(L, .5, -4.9, -3.2, 1.6, 1.95, 'steel', rot=('x', -10, (0, -3.3, 1.5))); m.b(L, .5, -4.9, -3.0, 5.7, 6.05, 'steel', rot=('x', -10, (0, -3.3, 1.5)))
    m.b(L, .5, -3.35, -3.0, 1.6, 6.0, 'steel', rot=('x', -10, (0, -3.3, 1.5)))
    m.b('trigger', .3, -2.9, -1.8, -.3, .0, 'chrome')
    m.b('hammer', .4, .6, 1.8, 2.7, 3.2, s, rot=('x', -24, (0, .6, 2.8))); m.b('hammer', .54, 1.65, 1.95, 2.9, 3.6, s, rot=('x', -24, (0, .6, 2.8)))
    # dipçik: düz ince bilek, pirinç taban
    m.b('body', 1.24, -2.1, .3, 2.4, 6.6, w, rot=('x', 10, (0, -.8, 2.6)))
    m.cb('body', 1.44, -3.4, -.6, 6.0, 13.6, w, .3, paint=[('side', 7.6, -2.2, 12.4, -2.1, .7)]); m.b('body', 1.4, -4.5, -2.6, 8.6, 13.6, w, rot=('x', -9, (0, -3.2, 8.6)))
    m.b('body', 1.5, -5.0, -.5, 13.5, 14.0, 'brass')
    m.cyl('shell', .36, -1.5, .6, 'brass'); m.cyl('shell', .28, -2.1, -1.5, 'copper')
    m.b('iron', .9, 1.05, 1.4, -4.2, -3.2, s); m.pair('iron', .16, .44, 1.35, 1.92, -3.9, -3.5, s); m.pair('iron', .22, .38, 1.66, 1.82, -3.52, -3.46, 'gdot', glow=True)
    m.b('iron', .5, .95, 1.2, -20.9, -20.0, s); m.b('iron', .15, 1.15, 1.8, -20.6, -20.2, s); m.b('iron', .2, 1.62, 1.82, -20.22, -20.14, 'brass')
    m.anchor = dict(muzzle=(0, .55, -21.84), optic=(0, 1.2, -.6), iron=(0, 1.8, -3.6), under=(0, -1.35, -11.6), laser=(.9, .4, -9.0),
                    eject=(1, .5, -1.8), rhand=(0, -3.0, 4.4), lhand=(0, -1.6, -9.6), mag=(.6, -.7, .8), charge=(0, -3.4, 3.4), hinge=(0, -1.7, -1.9), hip=(4.0, -4.4, -8.0))
    return m


def ys12():
    from silahlar import grip, trigger, tube_sights
    m = Model('ys12'); d = 'dsteel'; p = 'dtan'
    m.cb('body', 1.9, -1.5, 1.25, -7.4, 3.2, d, .26, paint=[('side', -7.2, -.95, 3.0, -.86, .62)])
    m.rail('body', 1.4, 1.2, -7.2, 3.0, d, .36, .8)
    m.bx('body', .95, 1.0, -.35, .75, -4.6, -.9, 'dark'); m.bx('bolt', .9, .98, -.25, .65, -4.5, -1.1, 'chrome'); m.bx('bolt', .95, 1.75, .1, .45, -4.2, -3.8, 'chrome')
    m.b('body', 1.6, -2.4, -1.4, -6.6, 2.6, p); m.b('body', 1.86, -3.4, -1.4, -6.2, -1.9, p, paint=[('side', -5.8, -3.1, -2.3, -2.98, 1.35)])
    trigger(m, -1.9, 1.1, -2.3, 1.7, mat=p); grip(m, 1.1, -2.3, 4.2, 16, p)
    # kundak: delikli kılıf, kalın namlu, gaz borusu
    m.cb('body', 1.95, -1.25, 1.15, -16.4, -7.3, p, .32, paint=[('side', z, -.4, z + .9, .35, (14, 14, 17)) for z in (-15.4, -13.6, -11.8, -10.0)])
    m.rail('body', 1.4, 1.1, -16.2, -7.5, d, .36, .8)
    m.b('body', 2.05, -1.35, -.8, -16.6, -7.2, p)
    m.cyl('body', .62, -20.6, -16.0, 'steel', y=.1); m.cyl('muzzle', .8, -22.4, -20.2, d, y=.1); m.cyl('muzzle', .5, -22.46, -22.2, 'dark', y=.1)
    for z in (-21.8, -21.2): m.pair('muzzle', .72, .84, -.2, .4, z, z + .3, 'dark')
    # iskelet dipçik
    m.cyl('body', .6, 3.0, 10.4, d, y=.0); m.b('body', 1.3, .4, 1.1, 5.2, 12.0, p)
    m.b('body', 1.2, -3.6, -2.9, 5.2, 12.0, p, rot=('x', 23, (0, -3.2, 12.0))); m.b('body', 1.5, -4.4, 1.2, 11.8, 12.7, 'rubber', paint=[('back', -1, y, 1, y + .14, .6) for y in (-4, -3, -2, -1, 0)])
    # kutu şarjör
    tx = [('side', z, -20, z + .16, 9, .66) for z in (-5.2, -4.2, -3.2)]
    m.b('mag', 1.5, -8.2, -3.2, -5.9, -2.3, p, paint=tx); m.b('mag', 1.62, -8.6, -8.0, -6.1, -2.1, d); m.b('mag', 1.56, -4.2, -3.9, -5.95, -2.25, d)
    m.b('magtop', .9, -3.3, -2.6, -5.6, -4.9, 'brass'); m.b('magtop', .86, -3.25, -2.65, -4.9, -2.8, 'red')
    tube_sights(m, 1.6, -15.4, 3.0, 1.5)
    m.anchor = dict(muzzle=(0, .1, -22.46), optic=(0, 1.58, -1.6), iron=(0, 3.0, 1.6), under=(0, -1.4, -13.0), laser=(1.05, 0, -14.6),
                    eject=(1, .2, -2.8), rhand=(0, -4.2, 2.1), lhand=(0, -1.5, -11.8), mag=(0, -5.8, -4.1), charge=(1.6, .2, -4.0), hip=(4.1, -4.6, -8.4))
    return m


def fs45():
    from silahlar import grip, trigger, tube_sights
    m = Model('fs45'); d = 'dsteel'; p = 'poly'
    m.cb('body', 1.56, -1.1, 1.05, -5.6, 3.0, d, .22, paint=[('side', -5.4, -.45, 2.8, -.36, .64)])
    m.rail('body', 1.36, 1.0, -5.4, 2.8, d, .36, .8)
    m.bx('body', .78, .84, -.15, .6, -3.6, -.8, 'dark'); m.bx('bolt', .72, .82, -.05, .5, -3.5, -1.0, 'chrome'); m.bx('bolt', -1.5, -.72, .2, .52, -4.6, -4.2, 'steel')
    m.b('body', 1.44, -2.1, -1.0, -5.2, 2.8, p); m.b('body', 1.62, -3.3, -1.0, -5.0, -1.9, p)
    trigger(m, -1.8, 1.1, -2.0, 1.7, mat=p); grip(m, 1.1, -2.0, 4.1, 17)
    # tam boy susturucu: namlunun kendisi
    m.cyl('muzzle', 1.12, -20.4, -8.6, p, y=.0); m.cyl('muzzle', 1.2, -20.6, -19.9, d); m.cyl('muzzle', 1.2, -9.0, -8.4, d); m.cyl('muzzle', .42, -20.66, -20.4, 'dark')
    for z in (-18.4, -16.4, -14.4, -12.4): m.cyl('muzzle', 1.16, z, z + .24, d)
    # el kundağı susturucunun dibini sarar
    m.cb('body', 1.9, -1.35, 1.15, -11.6, -5.5, p, .34, paint=[('side', z, -.5, z + .26, .5, .55) for z in (-11.0, -10.2, -9.4, -8.6, -7.8, -7.0)])
    m.rail('body', 1.36, 1.1, -11.4, -5.6, d, .26, .8)
    # katlanır tel dipçik ve yanak yastığı
    m.pair('body', .5, .78, .2, .5, 3.0, 11.4, 'steel'); m.b('body', 1.5, .4, 1.1, 5.0, 9.6, p); m.b('body', 1.3, -3.9, .9, 11.2, 12.0, 'rubber')
    m.pair('body', .5, .78, -2.6, -2.3, 3.9, 11.4, 'steel', rot=('x', 20.5, (0, -2.4, 11.4)))
    # düz şarjör
    m.b('mag', 1.16, -8.6, -3.2, -4.6, -2.3, d, rot=('x', 4, (0, -3.2, -3.4)), paint=[('side', z, -20, z + .13, 9, .64) for z in (-4.0, -3.4, -2.9)])
    m.b('mag', 1.28, -9.0, -8.5, -4.8, -2.1, p, rot=('x', 4, (0, -3.2, -3.4))); m.b('magtop', .5, -3.25, -2.8, -4.3, -2.7, 'brass')
    tube_sights(m, 1.4, -10.6, 2.7, 1.3)
    m.anchor = dict(muzzle=(0, 0, -20.66), optic=(0, 1.36, -1.6), iron=(0, 2.7, 1.4), under=(0, -1.35, -9.6), laser=(1.0, 0, -10.6),
                    eject=(1, .2, -2.2), rhand=(0, -3.9, 2.1), lhand=(0, -1.5, -8.6), mag=(0, -5.8, -3.4), charge=(-1.4, .4, -4.4), hip=(4.0, -4.5, -8.6))
    return m


def bl40():
    from silahlar import trigger, grip
    m = Model('bl40'); s = 'steel'; d = 'dsteel'; w = 'dolive'
    # kırılan kalın namlu
    m.cyl('barrel', 1.42, -13.4, -1.0, d, y=.5); m.cyl('barrel', 1.56, -13.8, -12.8, s, y=.5); m.cyl('barrel', 1.5, -2.2, -.9, s, y=.5); m.cyl('barrel', 1.16, -13.86, -13.6, 'dark', y=.5)
    m.b('barrel', .7, 1.8, 2.05, -12.6, -1.2, d)
    m.cb('barrel', 2.5, -1.5, .5, -10.8, -3.0, w, .4, paint=[('side', z, -1.0, z + .3, .1, .6) for z in (-10.2, -9.2, -8.2, -7.2, -6.2, -5.2, -4.2)])
    m.pair('barrel', .42, .52, 1.9, 3.7, -9.4, -9.2, s); m.b('barrel', 1.04, 3.5, 3.7, -9.4, -9.2, s); m.b('barrel', 1.04, 2.7, 2.82, -9.4, -9.2, s)
    m.b('barrel', .12, 2.0, 3.0, -9.38, -9.22, 'gdot', glow=True)
    # gövde
    m.cb('body', 2.3, -1.7, 1.7, -.9, 3.2, d, .34, paint=[('side', -.8, -1.0, 3.0, -.9, .64)])
    m.b('body', 2.4, -.5, .5, .2, .9, s); m.b('body', 2.4, .6, 1.1, 2.0, 2.6, s); m.b('body', 1.4, -2.1, -1.2, -1.8, .4, d)
    m.b('hammer', .7, 1.6, 2.2, 1.6, 2.6, s)                                # kapak mandalı
    m.pair('iron', .24, .56, 1.65, 2.7, 1.0, 1.4, d); m.pair('iron', .3, .5, 2.4, 2.6, 1.38, 1.44, 'gdot', glow=True)
    trigger(m, -1.8, 1.2, -1.6, 1.8, mat=d); grip(m, 1.2, -1.6, 4.2, 18)
    # dipçik
    m.cyl('body', .64, 3.0, 8.6, d, y=.1); m.cb('body', 1.6, -3.2, 1.0, 6.6, 12.0, w, .3, paint=[('side', 7.4, -1.2, 11.2, -1.05, .6)]); m.b('body', 1.7, -3.6, 1.2, 11.9, 12.8, 'rubber')
    # mermi: pirinç dip, zeytin gövde, sarı burun
    m.cyl('shell', 1.12, -3.4, -.9, 'brass', y=.5); m.cyl('shell', 1.2, -1.2, -.9, 'copper', y=.5); m.cyl('shell', 1.06, -5.0, -3.4, 'olive', y=.5); m.cyl('shell', .84, -5.7, -5.0, 'yellow', y=.5); m.cyl('shell', .5, -6.1, -5.7, 'yellow', y=.5)
    m.anchor = dict(muzzle=(0, .5, -13.86), optic=(0, 1.7, .6), iron=(0, 2.55, 1.2), under=(0, -1.5, -8.0), laser=(1.4, .4, -6.0),
                    eject=(1, 0, 0), rhand=(0, -3.5, 2.2), lhand=(0, -1.7, -7.0), mag=(0, -1.9, -1.2), charge=(.9, 0, 2.6), hinge=(0, -1.5, -.8), hip=(4.2, -4.4, -8.6))
    return m


YENI = dict(rv44=rv44, lk30=lk30, ys12=ys12, fs45=fs45, bl40=bl40)
