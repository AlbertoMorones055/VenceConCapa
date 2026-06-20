import {onSchedule} from "firebase-functions/v2/scheduler";
import * as admin from "firebase-admin";

admin.initializeApp();

const db = admin.firestore();

export const sendScheduledNotifications = onSchedule(
  {
    schedule: "every 1 minutes",
    timeZone: "America/Mexico_City",
  },
  async () => {
    const now = admin.firestore.Timestamp.now();

    const snapshot = await db
      .collection("notificationQueue")
      .where("active", "==", true)
      .where("sent", "==", false)
      .where("nextSendAt", "<=", now)
      .get();

    if (snapshot.empty) {
      console.log("No hay notificaciones pendientes.");
      return;
    }

    console.log(`Notificaciones pendientes: ${snapshot.size}`);

    for (const doc of snapshot.docs) {
      const notification = doc.data();

      const patientId = notification.patientId;
      const title = notification.title || "VenceConCapa";
      const body = notification.body || "Tienes una notificación pendiente.";
      const type = notification.type || "general";
      const repeatDaily = notification.repeatDaily === true;

      if (!patientId) {
        console.log(`Documento sin patientId: ${doc.id}`);
        continue;
      }

      const tokensSnapshot = await db
        .collection("patients")
        .doc(patientId.toString())
        .collection("tokens")
        .get();

      if (tokensSnapshot.empty) {
        console.log(`Paciente ${patientId} no tiene tokens registrados.`);
        continue;
      }

      const tokens = tokensSnapshot.docs
        .map((tokenDoc) => tokenDoc.data().token)
        .filter((token) => typeof token === "string" && token.length > 0);

      if (tokens.length === 0) {
        console.log(`Paciente ${patientId} no tiene tokens válidos.`);
        continue;
      }

      const message = {
        tokens: tokens,
        notification: {
          title: title,
          body: body,
        },
        data: {
          type: type,
          patientId: patientId.toString(),
        },
        android: {
          priority: "high" as const,
          notification: {
            channelId: "vence_con_capa_channel",
            sound: "default",
          },
        },
      };

      try {
        const response = await admin.messaging().sendEachForMulticast(message);

        console.log(
          `Enviadas: ${response.successCount}, fallidas: ${response.failureCount}`
        );

        if (repeatDaily) {
          const currentNextSendAt = notification.nextSendAt.toDate();
          const nextDate = new Date(currentNextSendAt);
          nextDate.setDate(nextDate.getDate() + 1);

          await doc.ref.update({
            nextSendAt: admin.firestore.Timestamp.fromDate(nextDate),
            sent: false,
            active: true,
            lastSentAt: now,
          });

          console.log(`Notificación diaria reprogramada: ${doc.id}`);
        } else {
          await doc.ref.update({
            sent: true,
            active: false,
            lastSentAt: now,
          });

          console.log(`Notificación única marcada como enviada: ${doc.id}`);
        }
      } catch (error) {
        console.error(`Error enviando notificación ${doc.id}:`, error);
      }
    }
  }
);