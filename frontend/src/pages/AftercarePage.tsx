export function AftercarePage() {
  return (
    <section className="aftercare-page">
      <div className="section-heading">
        <span className="eyebrow">Уход за татуировкой</span>
        <h1>Как ухаживать?</h1>
      </div>

      <div className="aftercare-grid">
        <article className="aftercare-card">
          <span>01</span>
          <h2>Первые 2 часа</h2>
          <p>Не снимайте защитную пленку раньше, чем советовал мастер. Не касайтесь свежей татуировки грязными руками.</p>
        </article>
        <article className="aftercare-card">
          <span>02</span>
          <h2>Очищение</h2>
          <p>Снимите пленку после указанного времени, промойте кожу прохладной водой и мягкой безароматной пеной. Не используйте губку.</p>
        </article>
        <article className="aftercare-card">
          <span>03</span>
          <h2>Увлажнение</h2>
          <p>Аккуратно промокните кожу одноразовой салфеткой и нанесите тонкий слой рекомендованного мастером средства.</p>
        </article>
        <article className="aftercare-card">
          <span>04</span>
          <h2>Заживление</h2>
          <p>Повторяйте уход 2-3 раза в день. Не царапайте и не сдирайте корочки. Не купайте тело в ванной, море и бассейне.</p>
        </article>
        <article className="aftercare-card">
          <span>05</span>
          <h2>Солнечные лучи</h2>
          <p>До полного заживления не используйте сауну, баню и солярий. На полностью зажившую татуировку наносите SPF 50.</p>
        </article>
        <article className="aftercare-card warning">
          <span>Важно</span>
          <h2>Когда обратиться в студию</h2>
          <p>При сильном отеке, нагревании, гнойных выделениях или температуре свяжитесь с мастером или обратитесь к врачу.</p>
        </article>
      </div>
    </section>
  )
}
