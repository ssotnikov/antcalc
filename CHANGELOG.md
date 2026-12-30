# AntCalc · Изменения после 2.15.3 / Changes since 2.15.3

## Русский

- В «Расчете размеров» и Ground Plane появилась проверка штыря и антенны с четырьмя противовесами в OpenNEC. Сравнивайте графики КСВ, R и X на двух сетках, частоту резонанса и частоту минимума КСВ. Выберите угол на вертикальной диаграмме направленности, чтобы узнать усиление. Дополнено руководство пользователя на русском и английском языках.
- В «Таблице длин антенн» появилась вкладка Hexbeam для диапазонов 20, 17, 15, 12 и 10 м. Выберите медный провод без изоляции или в ПВХ, чтобы узнать длины элементов и общий расход провода. В разделе сборки есть разметка распорок и стойки. В справочнике доступны две иллюстрации и интерактивная схема.
- В версии для RuStore доступны карточка обновления и ручная проверка в меню. Если установка затянулась, можно проверить статус или открыть RuStore. После перезапуска AntCalc уточняет статус без повторного запуска установки. Кнопка «Позже» откладывает напоминание на сутки.

- В разделе «Инструменты» появилась таблица длин антенн для девяти диапазонов от 160 м до 70 см. Нажмите на диапазон, чтобы сравнить длину штыря, полную длину двух типов диполей и длину каждого плеча Inverted V с углом 90°.
- Справочник антенн открывается быстрее. 
- При масштабировании Яги — Уда выбранный элемент отмечен тонкой линией слева в таблицах и выделен тем же цветом на схеме. Исправили выбор элемента при удалении директора.
- Исправили отображение экрана «Масштабирование Яги — Уда».
- В «Расчете размеров» можно быстро выбрать частоту и коэффициент укорочения, сравнить штырь и диполь на схеме и проверить другую частоту на графике до применения.
- Из результата можно сразу перейти к подстройке выбранной антенны. Целевая частота общая для двух экранов. Для штыря и диполя отдельно сохраняются длина и резонанс.
- Введите частоту вручную или выберите ее на трассе S1P по переходу реактивности через ноль, минимуму КСВ или конкретной точке. Минимум КСВ может отличаться от резонанса.
- Подстройка показывает длину до и после изменения и поправку для каждого плеча диполя. Можно записать до 20 замеров за сеанс для каждой антенны. Для предварительной оценки доступна расчетная длина.
- На экране RC-цепи появилась схема заряда и разряда в цепи постоянного тока. Запустите демонстрацию или выберите момент на графике, чтобы увидеть напряжение, ток, мощность на резисторе и энергию конденсатора.
- В конвертере можно выбрать категорию и типовое значение, а затем нажать на нужный результат, чтобы показать его крупно.
- В автомобильной карточке можно сравнить свои замеры на 145 и 430 МГц, попробовать пример и вернуться к своим значениям. Для данных NIJ на 150 и 460 МГц добавили таблицу по секторам и выбор видимых кривых.
- На графике КСВ можно перемещать порог и увеличивать найденную полосу. Введите границы нужного диапазона, чтобы проверить перекрытие и запас по частоте.
- В масштабировании Яги — Уда появились переходы между разделами, редактор элементов и сравнение геометрии. Графики КСВ, Смита и направленности OpenNEC используют общий выбор частоты.
- В калькуляторе RC-цепи переработаны поля и выбор единиц, пояснения ошибок, график и таблица характерных точек. Результаты легче читать на узком экране.
- В импорте S1P проще найти действия с замерами и перейти к расчету полосы по КСВ. На экране полосы виднее итог и состояние без найденных диапазонов.
- **Потери в фидере при рассогласовании.** Оценка потерь и мощности на нагрузке с учетом отражения сигнала.
- **Яги — Уда и OpenNEC.** Пояснения рядом с входным импедансом, КСВ, усилением и отношением вперед/назад. Для прямого диполя добавлены графики R, X и КСВ по частоте и сравнение двух сеток сегментации.
- **Границы расчетов.** Уточнены допущения для Моксона, диполя, J-антенны и HB9CV. Для HB9CV добавлена опубликованная конструкция на 2 м.
- **Измерения S1P, журнал и диаграмма Смита.** В результатах и сравнении видны опорное сопротивление, плоскость отсчета и условия измерения.
- **RC-цепь.** Расчет напряжения и времени при заряде и разряде конденсатора. Есть график и постоянная времени.
- **Размещение автомобильной антенны.** Сравнение 11 способов крепления на 800 МГц по каталогу Larsen и расчет по собственным замерам на 145 и 430 МГц.

## English

- Check a quarter-wave monopole and a Ground Plane antenna with four radials in OpenNEC. Compare the SWR, resistance and reactance plots for two segmentation settings. See resonance and minimum SWR separately, and select an elevation angle to read the gain. Updated the user guide in Russian and English.
- The antenna length table now includes Hexbeam for 20, 17, 15, 12 and 10 m. Choose bare or PVC-insulated copper wire to see element lengths and total wire requirements. The construction guide shows spreader and post markings. The handbook includes two illustrations and an interactive diagram.
- The RuStore edition offers an update card and manual checks in the menu. If installation stalls, you can check its status or open RuStore. On restart, AntCalc checks the status without starting another installation. “Later” postpones the reminder for 24 hours.

- Tools now includes an antenna length table for nine bands from 160 m to 70 cm. Tap a band to compare the length of a vertical whip, the overall lengths of half-wave and full-wave dipoles, and the length of each leg of a 90° inverted V.
- The antenna handbook opens faster.
- In Yagi–Uda scaling, a thin line on the left marks the selected element in both tables. The diagram highlights it in the same color. Fixed an issue with element selection after removing a director.
- Fixed the layout of the Yagi–Uda scaling screen.
- On the antenna sizing screen, you can quickly select a frequency and shortening factor, compare a monopole and a dipole on the diagram, and preview a different frequency on the graph before applying it.
- Go straight from the results to tuning the selected antenna. Both screens share the target frequency. The app saves the length and resonant frequency separately for the monopole and the dipole.
- Enter a frequency manually or select a reactance zero crossing, the SWR minimum, or a specific point on an S1P trace. The frequency of minimum SWR can differ from the resonant frequency.
- The tuning screen shows the current and predicted lengths and the adjustment for each dipole leg. Record up to 20 measurements per antenna per session. Use a calculated length for a preliminary estimate.
- The RC circuit screen now shows how a capacitor charges and discharges in a DC circuit. Run the demonstration or select a time on the graph to see voltage, current, power dissipated in the resistor, and energy stored in the capacitor.
- In the unit converter, choose a category and a preset value, then tap a result to enlarge it.
- In the vehicle antenna tool, compare your measurements at 145 and 430 MHz, try an example, and switch back to your own readings. The NIJ data at 150 and 460 MHz now includes a table by sector and controls for showing or hiding individual curves.
- Drag the threshold on the SWR graph and zoom in on a detected band. Enter the limits of your target frequency range to check coverage and the margin at each end.
- In Yagi–Uda scaling, jump between sections, edit elements, and compare the original and scaled geometries. The OpenNEC SWR plot, Smith chart, and radiation pattern share a frequency selector.
- Updated the RC calculator’s input fields, unit selectors, error messages, graph, and table of key points. Results are easier to read on narrow screens.
- On the S1P import screen, measurement actions and the link to the SWR bandwidth calculator are easier to find. The bandwidth screen now shows the result more clearly and indicates when no bands meet the threshold.
- **Feed-line loss with a mismatched load.** Estimate feed-line loss and power delivered to the load while accounting for signal reflections.
- **Yagi–Uda and OpenNEC.** Explanations appear next to input impedance, SWR, gain, and front-to-back ratio. For a straight dipole, you can now plot R, X, and SWR against frequency and compare two segmentation meshes.
- **Calculation limits.** Clarified the assumptions used for Moxon, dipole, J-pole, and HB9CV calculations. Added a published 2 m HB9CV design.
- **S1P measurements, project journal, and Smith chart.** Results and comparisons show the reference impedance, reference plane, and measurement conditions.
- **RC circuit.** Calculate voltage or time as a capacitor charges or discharges. View the graph and the time constant.
- **Vehicle antenna placement.** Compare 11 mounting options at 800 MHz using data from the Larsen catalog, or calculate differences from your own measurements at 145 and 430 MHz.
