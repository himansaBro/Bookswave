import Models from './js/models/EntityModels.js';
import ApiCliant from './js/api/ApiCliant.js';

async function loadWriter() {
  try {
    const response = await ApiCliant.get("/writer/1");
    const writer = Models.Writer.fromJson(response.data);
    console.log(writer.name); // Alice
  } catch (error) {
    console.error("Error fetching writer:", error);
  }
}

loadWriter();